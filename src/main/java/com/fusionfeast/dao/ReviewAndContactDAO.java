package com.fusionfeast.dao;

import com.fusionfeast.model.Review;
import com.fusionfeast.util.DBConnection;
import java.sql.*;
import java.util.*;

public class ReviewAndContactDAO {

    public List<Review> getApproved() throws SQLException {
        String sql = "SELECT r.*, CONCAT(c.first_name,' ',c.last_name) AS customer_name, "
                   + "c.city AS customer_city "
                   + "FROM reviews r "
                   + "JOIN customers c ON r.customer_id = c.customer_id "
                   + "WHERE r.is_approved = 1 "
                   + "ORDER BY r.created_at DESC";

        List<Review> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Review rev = new Review();
                rev.setReviewId   (rs.getInt      ("review_id"));
                rev.setCustomerId (rs.getInt      ("customer_id"));
                rev.setRating     (rs.getInt      ("rating"));
                rev.setReviewText (rs.getString   ("review_text"));
                rev.setApproved   (rs.getBoolean  ("is_approved"));
                rev.setCreatedAt  (rs.getTimestamp("created_at"));
                rev.setCustomerName(rs.getString  ("customer_name"));
                rev.setCustomerCity(rs.getString  ("customer_city"));
                list.add(rev);
            }
        }
        return list;
    }
}
