package lab4.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.AuthUser;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

@Component
public class CsrfInterceptor implements HandlerInterceptor {
    private static final String PARAM = "_csrf";
    private static final Set<String> SAVE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (SAVE_METHODS.contains(request.getMethod())) {
            return true;
        }

        var session = request.getSession(false);
        var user = session == null ? null : (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        String expected = user == null ? null : user.getCsrfToken();
        String actual = session == null ? null : request.getParameter(PARAM);

        if (expected == null || actual == null || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8)
        )) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token is missing or invalid");
            return false;
        }
        return true;
    }
}
