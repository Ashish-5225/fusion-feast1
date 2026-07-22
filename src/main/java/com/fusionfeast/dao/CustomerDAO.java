package com.fusionfeast.dao;

import com.fusionfeast.model.Customer;
import com.fusionfeast.util.DBConnection;
import java.sql.*;

public class CustomerDAO {

    public Customer findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM customers WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public int upsert(Customer c) throws SQLException {
        if (c.getEmail() == null || c.getEmail().trim().isEmpty()) {
            throw new SQLException("Customer email cannot be empty.");
        }
        String fn = c.getFirstName() != null ? c.getFirstName().trim() : "";
        String ln = c.getLastName() != null ? c.getLastName().trim() : "";
        String ph = c.getPhone() != null ? c.getPhone().trim() : "";
        String em = c.getEmail().trim();

        Customer existing = findByEmail(em);
        if (existing != null) {
            String sql = "UPDATE customers SET first_name=?, last_name=?, phone=? WHERE email=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, !fn.isEmpty() ? fn : existing.getFirstName());
                ps.setString(2, !ln.isEmpty() ? ln : existing.getLastName());
                ps.setString(3, !ph.isEmpty() ? ph : existing.getPhone());
                ps.setString(4, em);
                ps.executeUpdate();
            }
            return existing.getCustomerId();
        } else {
            String sql = "INSERT INTO customers (first_name, last_name, email, phone) VALUES (?,?,?,?)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, fn);
                ps.setString(2, ln);
                ps.setString(3, em);
                ps.setString(4, ph);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Failed to upsert customer.");
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId  (rs.getInt      ("customer_id"));
        c.setFirstName   (rs.getString   ("first_name"));
        c.setLastName    (rs.getString   ("last_name"));
        c.setEmail       (rs.getString   ("email"));
        c.setPhone       (rs.getString   ("phone"));
        c.setCity        (rs.getString   ("city"));
        c.setLoyaltyPts  (rs.getInt      ("loyalty_pts"));
        c.setRegisteredAt(rs.getTimestamp("registered_at"));
        return c;
    }
}
