package com.minichat.web;

import java.io.IOException;
import java.sql.SQLException;

import com.minichat.dao.RoomDao;
import com.minichat.model.Room;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** GET lists every room, POST creates a room and opens it. */
@WebServlet("/rooms")
public class RoomServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final RoomDao rooms = new RoomDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("rooms", rooms.findAll()); // for the side panel
            req.setAttribute("summaries", rooms.findSummaries());

            // doPost leaves an error here when a room could not be created. Show it once.
            HttpSession session = req.getSession();
            req.setAttribute("roomError", session.getAttribute("roomError"));
            session.removeAttribute("roomError");

            req.getRequestDispatcher("/WEB-INF/views/rooms.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Could not load the rooms", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String name = LoginServlet.param(req, "name").trim();
        try {
            String error = null;
            Room room = null;
            if (name.isEmpty() || name.length() > 30) {
                error = "Use 1 to 30 characters for the room name.";
            } else {
                room = rooms.create(name);
                if (room == null) {
                    error = "There is already a room with that name.";
                }
            }
            if (error != null) {
                req.getSession().setAttribute("roomError", error);
                resp.sendRedirect(req.getContextPath() + "/rooms");
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/chat?room=" + room.getId());
        } catch (SQLException e) {
            throw new ServletException("Could not create the room", e);
        }
    }
}
