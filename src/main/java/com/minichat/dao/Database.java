package com.minichat.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Connects to the MySQL database, creates the tables and hands out JDBC connections. */
public final class Database {

    private static String url;
    private static String user;
    private static String password;

    private Database() { }

    /** Remembers how to connect and creates the tables the first time. */
    public static void start(String url, String user, String password) throws SQLException {
        Database.url = url;
        Database.user = user;
        Database.password = password;
        try (Connection c = getConnection(); Statement s = c.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
                    username      VARCHAR(20)  NOT NULL UNIQUE,
                    password_hash VARCHAR(200) NOT NULL
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS rooms (
                    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(30) NOT NULL UNIQUE
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS messages (
                    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
                    room_id BIGINT NOT NULL,
                    user_id BIGINT NOT NULL,
                    body    VARCHAR(1000) NOT NULL,
                    sent_at BIGINT NOT NULL,
                    FOREIGN KEY (room_id) REFERENCES rooms(id),
                    FOREIGN KEY (user_id) REFERENCES users(id)
                )""");
            s.execute("""
                INSERT INTO rooms (name)
                SELECT 'General' WHERE NOT EXISTS (SELECT 1 FROM rooms)""");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** True if a value that must be unique, such as a username, is already saved. */
    static boolean isDuplicate(SQLException e) {
        return e.getSQLState() != null && e.getSQLState().startsWith("23");
    }
}
