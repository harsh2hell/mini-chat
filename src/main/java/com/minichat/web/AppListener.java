package com.minichat.web;

import java.sql.SQLException;

import com.minichat.dao.Database;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Opens the database when the app starts and closes it when the app stops. */
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        String file = System.getProperty("minichat.db",
                System.getProperty("user.home") + "/mini-chat-data/chat");
        try {
            Database.start("jdbc:h2:file:" + file);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not open the database at " + file, e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        Database.stop();
    }
}
