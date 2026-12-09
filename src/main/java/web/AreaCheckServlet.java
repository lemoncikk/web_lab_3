package web;

import jakarta.inject.Inject;
import jakarta.json.*;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AuthUser;
import model.PointOutcome;
import model.PointRequest;
import service.*;
import web.util.Helper;

import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

public class AreaCheckServlet extends HttpServlet {

    private static final int MAX_BODY_CHARS = 200_000;

    @Inject
    private BatchService batch;

    @Inject
    private IdempotencyService idempotency;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        AuthUser user = session == null ? null : (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        if (user == null) {
            Helper.writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "auth", "Требуется вход");
            return;
        }

        String contentType = req.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("application/json")) {
            Helper.writeError(resp, HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "contentType", "Ожидается application/json");
            return;
        }

        req.setCharacterEncoding("UTF-8");
        String body = readBody(req);
        if (body == null) {
            Helper.writeError(resp, HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "body", "Слишком большое тело запроса");
            return;
        }

        JsonStructure root;
        try (JsonReader reader = Json.createReader(new StringReader(body))) {
            root = reader.read();
        } catch (JsonException e) {
            Helper.writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "body", "Некорректный JSON");
            return;
        }

        boolean single = root instanceof JsonObject;
        JsonArray items = single
                ? Json.createArrayBuilder().add(root).build()
                : (JsonArray) root;

        List<BatchError> parseErrors = new ArrayList<>();
        List<PointRequest> requests = new ArrayList<>(items.size());

        for (int i = 0; i < items.size(); i++) {
            JsonValue item = items.get(i);
            if (item.getValueType() != JsonValue.ValueType.OBJECT) {
                parseErrors.add(new BatchError(i, "point", "Ожидается объект {x, y, r}"));
                continue;
            }
            JsonObject o = item.asJsonObject();
            PointRequest rq = new PointRequest();
            rq.setX(intField(o, "x", i, parseErrors));
            rq.setY(decimalField(o, "y", i, parseErrors));
            rq.setR(intField(o, "r", i, parseErrors));
            requests.add(rq);
        }

        if (!parseErrors.isEmpty()) {
            writeErrors(resp, parseErrors);
            return;
        }

        String idemKey = req.getHeader("Idempotency-Key");
        if (idemKey != null) {
            idemKey = idemKey.trim();
            if (idemKey.isEmpty() || idemKey.length() > 255) {
                Helper.writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Idempotency-Key", "Ключ: от 1 до 255 символов");
                return;
            }
        }

        List<PointOutcome> result;
        String responseBody;
        boolean replayed = false;
        try {
            if (idemKey == null) {
                responseBody = buildResponse(single, batch.process(user.getId(), requests));
            } else {
                String hash = sha256Hex(body);
                IdempotencyService.Result r;
                try {
                    r = idempotency.execute(user.getId(), idemKey, hash,
                            () -> buildResponse(single, batch.process(user.getId(), requests)));
                } catch (RuntimeException e) {
                    if (!isUniqueViolation(e)) throw e;
                    r = idempotency.replay(user.getId(), idemKey, hash);
                }
                responseBody = r.body();
                replayed = r.replayed();
            }
        } catch (BatchValidationException e) {
            writeErrors(resp, e.getErrors());
            return;
        } catch (IdempotencyConflictException e) {
            Helper.writeError(resp, HttpServletResponse.SC_CONFLICT,
                    "Idempotency-Key", "Ключ уже использован с другим телом запроса");
            return;
        }

        if (replayed) {
            resp.setHeader("Idempotent-Replayed", "true");
        }
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(responseBody);
    }

    private static String readBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[4096];
        var reader = req.getReader();
        int n;
        while ((n = reader.read(buf)) != -1) {
            sb.append(buf, 0, n);
            if (sb.length() > MAX_BODY_CHARS) {
                return null;
            }
        }
        return sb.toString();
    }

    private static Integer intField(JsonObject o, String name, int index, List<BatchError> errors) {
        JsonValue v = o.get(name);
        if (v == null || v.getValueType() == JsonValue.ValueType.NULL) {
            return null;                       // «нет значения» поймает @NotNull
        }
        if (v.getValueType() == JsonValue.ValueType.NUMBER) {
            JsonNumber n = (JsonNumber) v;
            if (n.isIntegral()) {
                try {
                    return n.intValueExact();
                } catch (ArithmeticException ignored) {

                }
            }
        }
        errors.add(new BatchError(index, name, "Ожидается целое число"));
        return null;
    }

    private static BigDecimal decimalField(JsonObject o, String name, int index, List<BatchError> errors) {
        JsonValue v = o.get(name);
        if (v == null || v.getValueType() == JsonValue.ValueType.NULL) {
            return null;
        }
        if (v.getValueType() == JsonValue.ValueType.NUMBER) {
            return ((JsonNumber) v).bigDecimalValue();
        }
        errors.add(new BatchError(index, name, "Ожидается число"));
        return null;
    }

    private static void writeErrors(HttpServletResponse resp, List<BatchError> errors) throws IOException {
        JsonArrayBuilder arr = Json.createArrayBuilder();
        for (BatchError e : errors) {
            arr.add(Json.createObjectBuilder()
                    .add("index", e.index())
                    .add("field", e.field())
                    .add("message", e.message()));
        }
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(Json.createObjectBuilder().add("errors", arr).build().toString());
    }

    private static String buildResponse(boolean single, List<PointOutcome> result) {
        if (single) {
            return Json.createObjectBuilder().add("hit", result.get(0).hit()).build().toString();
        }
        JsonArrayBuilder arr = Json.createArrayBuilder();
        for (PointOutcome p : result) {
            arr.add(Json.createObjectBuilder()
                    .add("x", p.x()).add("y", p.y()).add("r", p.r()).add("hit", p.hit()));
        }
        return Json.createObjectBuilder()
                .add("count", result.size()).add("results", arr).build().toString();
    }

    private static String sha256Hex(String s) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean isUniqueViolation(Throwable t) {
        for (; t != null; t = t.getCause()) {
            if (t instanceof SQLException s && "23505".equals(s.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}