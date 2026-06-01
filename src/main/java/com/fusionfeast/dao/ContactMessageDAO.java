package com.fusionfeast.dao;

import com.fusionfeast.model.ContactMessage;
import com.fusionfeast.util.DBConnection;
import java.sql.*;
import java.util.*;

public class ContactMessageDAO {

    public int insert(ContactMessage msg) throws SQLException {
        String sql = "INSERT INTO contact_messages (name, email, subject, message) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, msg.getName());
            ps.setString(2, msg.getEmail());
            ps.setString(3, msg.getSubject());
            ps.setString(4, msg.getMessage());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) return k.getInt(1);
            }
        }
        return -1;
    }

    public List<ContactMessage> getUnread() throws SQLException {
        String sql = "SELECT * FROM contact_messages WHERE is_read = 0 ORDER BY sent_at DESC";
        List<ContactMessage> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ContactMessage m = new ContactMessage();
                m.setMessageId(rs.getInt      ("message_id"));
                m.setName     (rs.getString   ("name"));
                m.setEmail    (rs.getString   ("email"));
                m.setSubject  (rs.getString   ("subject"));
                m.setMessage  (rs.getString   ("message"));
                m.setRead     (rs.getBoolean  ("is_read"));
                m.setSentAt   (rs.getTimestamp("sent_at"));
                list.add(m);
            }
        }
        return list;
    }
}
