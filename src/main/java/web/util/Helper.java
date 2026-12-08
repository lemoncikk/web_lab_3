package web.util;

import jakarta.json.Json;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class Helper {
    public static void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(Json.createObjectBuilder()
                .add("errors", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder().add("field", "auth").add("message", message)))
                .build().toString());
    }
    public static void writeError(HttpServletResponse resp, int status, String field, String message)
            throws IOException {
        resp.setStatus(status);
        resp.getWriter().write(Json.createObjectBuilder()
                .add("errors", Json.createArrayBuilder()
                        .add(Json.createObjectBuilder().add("field", field).add("message", message)))
                .build().toString());
    }
}
