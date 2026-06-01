package com.fusionfeast.dao;

import com.fusionfeast.model.Dish;
import com.fusionfeast.util.DBConnection;
import java.sql.*;
import java.util.*;

public class DishDAO {

    public List<Dish> getAvailableMenu() throws SQLException {
        String sql = "SELECT d.*, c.name AS category_name "
                   + "FROM dishes d JOIN categories c ON d.category_id = c.category_id "
                   + "WHERE d.is_available = 1 ORDER BY c.display_order, d.dish_id";
        return query(sql);
    }

    public List<Dish> getByCategory(String categoryName) throws SQLException {
        String sql = "SELECT d.*, c.name AS category_name "
                   + "FROM dishes d JOIN categories c ON d.category_id = c.category_id "
                   + "WHERE d.is_available = 1 AND LOWER(c.name) = LOWER(?) "
                   + "ORDER BY d.dish_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoryName);
            return collectResults(ps);
        }
    }

    public List<Dish> getFeatured() throws SQLException {
        String sql = "SELECT d.*, c.name AS category_name "
                   + "FROM dishes d JOIN categories c ON d.category_id = c.category_id "
                   + "WHERE d.is_available = 1 AND d.is_featured = 1";
        return query(sql);
    }

    public Dish getById(int dishId) throws SQLException {
        String sql = "SELECT d.*, c.name AS category_name "
                   + "FROM dishes d JOIN categories c ON d.category_id = c.category_id "
                   + "WHERE d.dish_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dishId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    private List<Dish> query(String sql) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return collectResults(ps);
        }
    }

    private List<Dish> collectResults(PreparedStatement ps) throws SQLException {
        List<Dish> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Dish mapRow(ResultSet rs) throws SQLException {
        Dish d = new Dish();
        d.setDishId      (rs.getInt       ("dish_id"));
        d.setCategoryId  (rs.getInt       ("category_id"));
        d.setCategoryName(rs.getString    ("category_name"));
        d.setName        (rs.getString    ("name"));
        d.setDescription (rs.getString    ("description"));
        d.setPrice       (rs.getBigDecimal("price"));
        d.setIcon        (rs.getString    ("icon"));
        d.setTag         (rs.getString    ("tag"));
        d.setTagLabel    (rs.getString    ("tag_label"));
        d.setAvailable   (rs.getBoolean   ("is_available"));
        d.setFeatured    (rs.getBoolean   ("is_featured"));
        int cal = rs.getInt("calories");
        if (!rs.wasNull()) d.setCalories(cal);
        d.setCreatedAt   (rs.getTimestamp ("created_at"));
        return d;
    }
}
