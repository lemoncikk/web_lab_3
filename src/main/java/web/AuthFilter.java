package web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AuthUser;

import java.io.IOException;
import java.util.Set;

@WebFilter(filterName = "AuthFilter", urlPatterns = "/*")
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PAGES = Set.of("/login.xhtml", "/register.xhtml");
    private static final Set<String> ADMIN_PAGES = Set.of("/admin.xhtml");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());

        if (path.startsWith("/jakarta.faces.resource/") || path.startsWith("/static/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        AuthUser user = session == null ? null : (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        boolean publicPage = PUBLIC_PAGES.contains(path);
        boolean adminPage = ADMIN_PAGES.contains(path);

        if (user != null && publicPage) {
            resp.sendRedirect(req.getContextPath() + "/index.xhtml");
            return;
        }

        if (user != null && !user.isAdmin() && adminPage) {
            forbid(req, resp, path);
            return;
        }

        if (user == null && !publicPage) {
            reject(req, resp, path);
            return;
        }

        resp.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }

    private void reject(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        if (path.startsWith("/api")) {
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"errors\":[{\"field\":\"auth\",\"message\":\"Требуется вход\"}]}");
            return;
        }
        String login = req.getContextPath() + "/login.xhtml";
        if ("partial/ajax".equals(req.getHeader("Faces-Request"))) {
            resp.setContentType("text/xml;charset=UTF-8");
            resp.getWriter().write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                    + "<partial-response><redirect url=\"" + login + "\"/></partial-response>");
            return;
        }
        resp.sendRedirect(login);
    }

    private void forbid(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendError(HttpServletResponse.SC_FORBIDDEN);
    }
}