package com.minichat.web;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

import com.minichat.dao.UserDao;
import com.minichat.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/login.jsp";

    private final UserDao users = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = param(req, "username").trim().toLowerCase(Locale.ROOT);
        String password = param(req, "password");
        try {
            User user = users.login(username, password);
            if (user == null) {
                req.setAttribute("error", "That username and password don't match.");
                req.getRequestDispatcher(VIEW).forward(req, resp);
                return;
            }
            signIn(req, user);
            resp.sendRedirect(req.getContextPath() + "/chat");
        } catch (SQLException e) {
            throw new ServletException("Could not sign in", e);
        }
    }

    /** Remembers the user in the session, under a new session id. */
    static void signIn(HttpServletRequest req, User user) {
        req.getSession();
        req.changeSessionId();
        req.getSession().setAttribute("user", user);
    }

    static String param(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : value;
    }
}
