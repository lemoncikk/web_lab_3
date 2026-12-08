package web;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.AuthUser;
import service.HistoryExportService;

import java.io.IOException;

import static web.util.Helper.writeError;

public class HistoryExportServlet extends HttpServlet {

    @Inject
    private HistoryExportService service;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        HttpSession session = req.getSession(false);
        AuthUser user = session == null ? null : (AuthUser) session.getAttribute(AuthUser.SESSION_KEY);
        if (user == null) {
            writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Требуется вход");
            return;
        }

        resp.setContentType("text/csv");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"history.csv\"");
        service.writeCsv(user.getId(), resp.getWriter());
    }
}