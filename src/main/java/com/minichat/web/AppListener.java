package com.minichat.web;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Properties;

import com.minichat.dao.Database;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Reads db.properties and connects to MySQL when the app starts. */
@WebListener
public class AppListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        String file = System.getProperty("minichat.config", "db.properties");
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(Path.of(file))) {
            config.load(reader);
            Class.forName("com.mysql.cj.jdbc.Driver");
            Database.start(config.getProperty("url"), config.getProperty("user"), config.getProperty("password"));
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + file, e);
        } catch (ClassNotFoundException | SQLException e) {
            throw new IllegalStateException("Could not connect to MySQL. Is it running, and is " + file + " right?", e);
        }
    }
}
