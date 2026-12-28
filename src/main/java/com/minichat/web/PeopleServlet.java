package com.minichat.web;

import java.io.IOException;
import java.sql.SQLException;

import com.minichat.dao.RoomDao;
import com.minichat.dao.UserDao;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Lists everyone who has an account. */
@WebServlet("/people")
public class PeopleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final UserDao users = new UserDao();
    private final RoomDao rooms = new RoomDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("rooms", rooms.findAll()); // for the side panel
            req.setAttribute("people", users.findPeople());
            req.getRequestDispatcher("/WEB-INF/views/people.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Could not load the people", e);
        }
    }
}
