package com.minichat.web;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.minichat.dao.RoomDao;
import com.minichat.model.Room;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Shows the chat page. The messages themselves come from MessagesServlet. */
@WebServlet("/chat")
public class ChatServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final RoomDao rooms = new RoomDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Room> all = rooms.findAll();
            Room current = all.get(0);
            for (Room room : all) {
                if (String.valueOf(room.getId()).equals(req.getParameter("room"))) {
                    current = room;
                }
            }
            req.setAttribute("rooms", all);
            req.setAttribute("current", current);

            req.getRequestDispatcher("/WEB-INF/views/chat.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Could not load the rooms", e);
        }
    }
}
