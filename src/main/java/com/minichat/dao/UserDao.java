package com.minichat.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.minichat.model.Person;
import com.minichat.model.User;
import com.minichat.util.Passwords;

public class UserDao {

    private static final String PERSON = """
            SELECT u.username, COUNT(m.id) AS messages,
                   COUNT(DISTINCT m.room_id) AS rooms, MAX(m.sent_at) AS last_sent_at
            FROM users u LEFT JOIN messages m ON m.user_id = u.id""";

    /** Saves a new user, or returns null if the username is taken. */
    public User create(String username, String password) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, Passwords.hash(password));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new User(keys.getLong(1), username);
            }
        } catch (SQLException e) {
            if (Database.DUPLICATE.equals(e.getSQLState())) {
                return null;
            }
            throw e;
        }
    }

    /** Returns the user if the username and password match, otherwise null. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password_hash FROM users WHERE username = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && Passwords.matches(password, rs.getString("password_hash"))) {
                    return new User(rs.getLong("id"), rs.getString("username"));
                }
                return null;
            }
        }
    }

    /** Everyone with an account, the most active first. */
    public List<Person> findPeople() throws SQLException {
        String sql = PERSON + " GROUP BY u.id, u.username ORDER BY messages DESC, u.username";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Person> people = new ArrayList<>();
            while (rs.next()) {
                people.add(readPerson(rs));
            }
            return people;
        }
    }

    public Person findPerson(long id) throws SQLException {
        String sql = PERSON + " WHERE u.id = ? GROUP BY u.id, u.username";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? readPerson(rs) : null;
            }
        }
    }

    public void changePassword(long id, String password) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
            ps.setString(1, Passwords.hash(password));
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    private static Person readPerson(ResultSet rs) throws SQLException {
        return new Person(rs.getString("username"), rs.getInt("messages"),
                rs.getInt("rooms"), rs.getLong("last_sent_at"));
    }
}
