package com.minichat.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.minichat.model.Message;
import com.minichat.model.Room;
import com.minichat.model.SentMessage;

public class MessageDao {

    public void create(long roomId, long userId, String body) throws SQLException {
        String sql = "INSERT INTO messages (room_id, user_id, body, sent_at) VALUES (?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, roomId);
            ps.setLong(2, userId);
            ps.setString(3, body);
            ps.setLong(4, System.currentTimeMillis());
            ps.executeUpdate();
        }
    }

    /** The newest 100 messages in a room with an id above afterId, oldest first. */
    public List<Message> findAfter(long roomId, long afterId) throws SQLException {
        String sql = """
                SELECT * FROM (
                    SELECT m.id, u.username, m.body, m.sent_at
                    FROM messages m JOIN users u ON u.id = m.user_id
                    WHERE m.room_id = ? AND m.id > ?
                    ORDER BY m.id DESC LIMIT 100
                ) AS latest ORDER BY id""";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, roomId);
            ps.setLong(2, afterId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Message> messages = new ArrayList<>();
                while (rs.next()) {
                    messages.add(new Message(rs.getLong("id"), rs.getString("username"),
                            rs.getString("body"), rs.getLong("sent_at")));
                }
                return messages;
            }
        }
    }

    /** The last five messages a person sent, newest first. */
    public List<SentMessage> findLatestBy(long userId) throws SQLException {
        String sql = """
                SELECT r.id, r.name, m.body, m.sent_at
                FROM messages m JOIN rooms r ON r.id = m.room_id
                WHERE m.user_id = ? ORDER BY m.id DESC LIMIT 5""";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<SentMessage> sent = new ArrayList<>();
                while (rs.next()) {
                    sent.add(new SentMessage(new Room(rs.getLong("id"), rs.getString("name")),
                            rs.getString("body"), rs.getLong("sent_at")));
                }
                return sent;
            }
        }
    }
}
