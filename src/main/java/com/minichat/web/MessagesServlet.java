package com.minichat.web;

import java.io.IOException;
import java.sql.SQLException;

import com.google.gson.Gson;
import com.minichat.dao.MessageDao;
import com.minichat.dao.RoomDao;
import com.minichat.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Used by chat.js. GET returns new messages as JSON, POST saves a message.
 * The browser sends a GET every 1.5 seconds with the last id it has seen.
 */
@WebServlet("/messages")
public class MessagesServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final MessageDao messages = new MessageDao();
    private final RoomDao rooms = new RoomDao();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            long room = Long.parseLong(LoginServlet.param(req, "room"));
            long after = Long.parseLong(LoginServlet.param(req, "after"));
            String json = gson.toJson(messages.findAfter(room, after));
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");
            resp.setHeader("Cache-Control", "no-store");
            resp.getWriter().write(json);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException e) {
            throw new ServletException("Could not load messages", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            long room = Long.parseLong(LoginServlet.param(req, "room"));
            String body = LoginServlet.param(req, "body").trim();
            if (body.isEmpty() || body.length() > 1000 || !rooms.exists(room)) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            // The author comes from the session, so nobody can post as someone else.
            User user = (User) req.getSession().getAttribute("user");
            messages.create(room, user.getId(), body);
            resp.setStatus(HttpServletResponse.SC_CREATED);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException e) {
            throw new ServletException("Could not save the message", e);
        }
    }
}
