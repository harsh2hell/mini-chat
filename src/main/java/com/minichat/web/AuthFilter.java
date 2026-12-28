package com.minichat.web;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Runs before the chat servlets and stops anyone who has not signed in. */
@WebFilter({"/chat", "/rooms", "/messages", "/people", "/profile"})
public class AuthFilter extends HttpFilter {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            chain.doFilter(req, resp);
        } else if (req.getServletPath().equals("/messages")) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED); // called from JavaScript
        } else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }
    }
}
