package com.minichat.web;

import java.io.IOException;
import java.sql.SQLException;

import com.minichat.dao.MessageDao;
import com.minichat.dao.RoomDao;
import com.minichat.dao.UserDao;
import com.minichat.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET shows your profile, POST changes your password. */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UserDao users = new UserDao();
    private final RoomDao rooms = new RoomDao();
    private final MessageDao messages = new MessageDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        try {
            req.setAttribute("rooms", rooms.findAll()); // for the side panel
            req.setAttribute("person", users.findPerson(user.getId()));
            req.setAttribute("sent", messages.findLatestBy(user.getId()));
            req.getRequestDispatcher("/WEB-INF/views/profile.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Could not load the profile", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        String current = LoginServlet.param(req, "current");
        String password = LoginServlet.param(req, "password");
        try {
            if (password.length() < 8 || password.length() > 100) {
                req.setAttribute("error", "Use a new password of 8 to 100 characters.");
            } else if (users.login(user.getUsername(), current) == null) {
                req.setAttribute("error", "Your current password isn't right.");
            } else {
                users.changePassword(user.getId(), password);
                resp.sendRedirect(req.getContextPath() + "/profile?changed=yes#password-section");
                return;
            }
            doGet(req, resp); // show the page again with the error
        } catch (SQLException e) {
            throw new ServletException("Could not change the password", e);
        }
    }
}
