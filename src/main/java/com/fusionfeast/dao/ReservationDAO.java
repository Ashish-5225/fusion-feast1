package com.fusionfeast.dao;

import com.fusionfeast.model.Customer;
import com.fusionfeast.model.Reservation;
import com.fusionfeast.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public int create(Reservation r, Customer c) throws SQLException {
        int customerId = customerDAO.upsert(c);
        r.setCustomerId(customerId);
        int tableId = findAvailableTable(r.getReservationDate(), r.getReservationTime(), r.getGuestCount());
        if (tableId == -1) return -1;
        r.setTableId(tableId);
        String sql = "INSERT INTO reservations "
                   + "(customer_id, table_id, reservation_date, reservation_time, "
                   + "guest_count, occasion, special_requests, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, 'confirmed')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, customerId);
            ps.setInt   (2, tableId);
            ps.setDate  (3, r.getReservationDate());
            ps.setTime  (4, r.getReservationTime());
            ps.setInt   (5, r.getGuestCount());
            ps.setString(6, r.getOccasion());
            ps.setString(7, r.getSpecialRequests());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Reservation insert failed.");
    }

    public List<Reservation> getTodaysReservations() throws SQLException {
        String sql = "SELECT r.*, CONCAT(c.first_name,' ',c.last_name) AS customer_name, "
                   + "c.phone AS customer_phone, t.table_number "
                   + "FROM reservations r "
                   + "JOIN customers c ON r.customer_id = c.customer_id "
                   + "LEFT JOIN tables t ON r.table_id = t.table_id "
                   + "WHERE r.reservation_date = CURDATE() "
                   + "ORDER BY r.reservation_time";
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Reservation> getAll() throws SQLException {
        String sql = "SELECT r.*, CONCAT(c.first_name,' ',c.last_name) AS customer_name, "
                   + "c.phone AS customer_phone, c.email AS customer_email, t.table_number "
                   + "FROM reservations r "
                   + "JOIN customers c ON r.customer_id = c.customer_id "
                   + "LEFT JOIN tables t ON r.table_id = t.table_id "
                   + "ORDER BY r.reservation_date DESC, r.reservation_time DESC";
        List<Reservation> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public boolean updateStatus(int reservationId, String status) throws SQLException {
        String sql = "UPDATE reservations SET status=? WHERE reservation_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt   (2, reservationId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cancel(int reservationId) throws SQLException {
        return updateStatus(reservationId, Reservation.STATUS_CANCELLED);
    }

    private int findAvailableTable(Date date, Time time, int guests) throws SQLException {
        String sql = "SELECT table_id FROM tables "
                   + "WHERE capacity >= ? AND is_available = 1 "
                   + "AND table_id NOT IN ("
                   + "  SELECT table_id FROM reservations "
                   + "  WHERE reservation_date = ? AND reservation_time = ? "
                   + "  AND status IN ('pending','confirmed') "
                   + "  AND table_id IS NOT NULL"
                   + ") ORDER BY capacity ASC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt (1, guests);
            ps.setDate(2, date);
            ps.setTime(3, time);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("table_id");
            }
        }
        return -1;
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setReservationId  (rs.getInt      ("reservation_id"));
        r.setCustomerId     (rs.getInt      ("customer_id"));
        r.setReservationDate(rs.getDate     ("reservation_date"));
        r.setReservationTime(rs.getTime     ("reservation_time"));
        r.setGuestCount     (rs.getInt      ("guest_count"));
        r.setOccasion       (rs.getString   ("occasion"));
        r.setSpecialRequests(rs.getString   ("special_requests"));
        r.setStatus         (rs.getString   ("status"));
        r.setCreatedAt      (rs.getTimestamp("created_at"));
        try { r.setCustomerName (rs.getString("customer_name"));  } catch (SQLException ignored) {}
        try { r.setCustomerPhone(rs.getString("customer_phone")); } catch (SQLException ignored) {}
        try { r.setCustomerEmail(rs.getString("customer_email")); } catch (SQLException ignored) {}
        try { r.setTableNumber  (rs.getString("table_number"));   } catch (SQLException ignored) {}
        int tid = rs.getInt("table_id");
        if (!rs.wasNull()) r.setTableId(tid);
        return r;
    }
}
