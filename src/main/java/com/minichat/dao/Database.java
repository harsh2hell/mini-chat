package com.minichat.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.h2.jdbcx.JdbcConnectionPool;

/** Opens the H2 database, creates the tables and hands out JDBC connections. */
public final class Database {

    /** Standard SQL state for "this value must be unique". */
    public static final String DUPLICATE = "23505";

    private static JdbcConnectionPool pool;

    private Database() { }

    public static void start(String url) throws SQLException {
        pool = JdbcConnectionPool.create(url, "sa", "");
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
                    room_id BIGINT NOT NULL REFERENCES rooms(id),
                    user_id BIGINT NOT NULL REFERENCES users(id),
                    body    VARCHAR(1000) NOT NULL,
                    sent_at BIGINT NOT NULL
                )""");
            s.execute("""
                INSERT INTO rooms (name)
                SELECT 'General' WHERE NOT EXISTS (SELECT 1 FROM rooms)""");
        }
    }

    public static Connection getConnection() throws SQLException {
        return pool.getConnection();
    }

    public static void stop() {
        if (pool != null) {
            pool.dispose();
        }
    }
}
