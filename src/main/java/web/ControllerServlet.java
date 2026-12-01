package web;

import jakarta.json.Json;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AuthUser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.io.IOException;

@WebServlet(name = "ControllerServlet", urlPatterns = "/api/*")
public class ControllerServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        AuthUser user = session == null ? null : (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        if (user == null) {
            writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Требуется вход");
            return;
        }

        if (!isSafeMethod(req.getMethod()) && !hasValidCsrfToken(req, user)) {
            writeError(resp, HttpServletResponse.SC_FORBIDDEN, "Неверный CSRF-токен");
            return;
        }
        // TODO: проверка ролей, когда появятся админские эндпоинты

        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        String target = switch (path) {
            case "/check"  -> "AreaCheckServlet";
            case "/export" -> "HistoryExportServlet";
            default        -> null;
        };

        if (target == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.getServletContext().getNamedDispatcher(target).forward(req, resp);
    }

    private static boolean isSafeMethod(String method) {
        return "GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method);
    }
    private static boolean hasValidCsrfToken(HttpServletRequest req, AuthUser user) {
        String token = req.getHeader("X-CSRF-Token");
        return token != null && MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8),
                user.getCsrfToken().getBytes(StandardCharsets.UTF_8));
    }

    private static void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(Json.createObjectBuilder()
                .add("errors", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder().add("field", "auth").add("message", message)))
                .build().toString());
    }
}