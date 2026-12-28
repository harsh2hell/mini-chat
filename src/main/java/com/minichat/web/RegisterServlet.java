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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/register.jsp";

    private final UserDao users = new UserDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String username = LoginServlet.param(req, "username").trim().toLowerCase(Locale.ROOT);
        String password = LoginServlet.param(req, "password");
        try {
            String error = null;
            User user = null;
            if (!username.matches("[a-z0-9_]{3,20}")) {
                error = "Use 3 to 20 letters, numbers or underscores for the username.";
            } else if (password.length() < 8 || password.length() > 100) {
                error = "Use a password of 8 to 100 characters.";
            } else {
                user = users.create(username, password);
                if (user == null) {
                    error = "That username is taken. Try another.";
                }
            }
            if (error != null) {
                req.setAttribute("error", error);
                req.getRequestDispatcher(VIEW).forward(req, resp);
                return;
            }
            LoginServlet.signIn(req, user);
            resp.sendRedirect(req.getContextPath() + "/chat");
        } catch (SQLException e) {
            throw new ServletException("Could not create the account", e);
        }
    }
}
