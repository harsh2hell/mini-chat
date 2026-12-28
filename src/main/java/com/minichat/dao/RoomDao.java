package com.minichat.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.minichat.model.Room;
import com.minichat.model.RoomSummary;

public class RoomDao {

    public List<Room> findAll() throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id, name FROM rooms ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            List<Room> rooms = new ArrayList<>();
            while (rs.next()) {
                rooms.add(new Room(rs.getLong("id"), rs.getString("name")));
            }
            return rooms;
        }
    }

    public boolean exists(long id) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM rooms WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Saves a new room, or returns null if the name is taken. */
    public Room create(String name) throws SQLException {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO rooms (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return new Room(keys.getLong(1), name);
            }
        } catch (SQLException e) {
            if (Database.DUPLICATE.equals(e.getSQLState())) {
                return null;
            }
            throw e;
        }
    }

    /** Every room with how much has been written in it. */
    public List<RoomSummary> findSummaries() throws SQLException {
        String sql = """
                SELECT r.id, r.name, COUNT(m.id) AS messages,
                       COUNT(DISTINCT m.user_id) AS people, MAX(m.sent_at) AS last_sent_at
                FROM rooms r LEFT JOIN messages m ON m.room_id = r.id
                GROUP BY r.id, r.name ORDER BY r.id""";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<RoomSummary> rooms = new ArrayList<>();
            while (rs.next()) {
                rooms.add(new RoomSummary(rs.getLong("id"), rs.getString("name"), rs.getInt("messages"),
                        rs.getInt("people"), rs.getLong("last_sent_at")));
            }
            return rooms;
        }
    }
}
