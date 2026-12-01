package web;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import model.AuthUser;
import model.PointRequest;
import model.PointResult;
import service.PointService;

import java.io.IOException;
import java.math.BigDecimal;

public class AreaCheckServlet extends HttpServlet {

    @Inject
    private PointService points;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");

        HttpSession session = req.getSession(false);
        AuthUser user = session == null ? null : (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        if (user == null) {
            writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "auth", "Требуется вход");
            return;
        }

        PointRequest p = new PointRequest();
        try {
            p.setX(toInt(req.getParameter("x")));
            p.setY(toDecimal(req.getParameter("y")));
            p.setR(toInt(req.getParameter("r")));
        } catch (NumberFormatException e) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "request", "Некорректный формат числа");
            return;
        }

        try {
            PointResult result = points.check(user.getId(), p);
            resp.getWriter().write(Json.createObjectBuilder().add("isHit", result.isHit()).build().toString());
        } catch (ConstraintViolationException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            JsonArrayBuilder errors = Json.createArrayBuilder();
            for (ConstraintViolation<?> v : e.getConstraintViolations()) {
                errors.add(Json.createObjectBuilder()
                        .add("field", v.getPropertyPath().toString())
                        .add("message", v.getMessage()));
            }
            resp.getWriter().write(Json.createObjectBuilder().add("errors", errors).build().toString());
        }
    }

    private static Integer toInt(String s) {
        return s == null || s.isBlank() ? null : Integer.valueOf(s.trim());
    }

    private static BigDecimal toDecimal(String s) {
        return s == null || s.isBlank() ? null : new BigDecimal(s.trim());
    }

    private static void writeError(HttpServletResponse resp, int status, String field, String message)
            throws IOException {
        resp.setStatus(status);
        resp.getWriter().write(Json.createObjectBuilder()
                .add("errors", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder().add("field", field).add("message", message)))
                .build().toString());
    }
}