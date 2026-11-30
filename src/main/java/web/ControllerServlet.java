package web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "ControllerServlet", urlPatterns = "/api/*")
public class ControllerServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String path = req.getPathInfo() == null ? "" : req.getPathInfo();

        // TODO: тут же проверка авторизации (пользователь залогинен?) для всех /api/*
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
}
