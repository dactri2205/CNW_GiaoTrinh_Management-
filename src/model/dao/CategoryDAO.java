package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.Category;

/**
 * Data Access Object for the categories table.
 */
public class CategoryDAO {

    /**
     * Returns all categories, optionally filtered by keyword on code or name.
     */
    public List<Category> findAll(String keyword) throws SQLException {
        List<Category> list = new ArrayList<>();
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        String sql = hasKeyword
                ? "SELECT id, code, name, description FROM categories "
                  + "WHERE code LIKE ? OR name LIKE ? ORDER BY id ASC"
                : "SELECT id, code, name, description FROM categories ORDER BY id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Finds a category by primary key id.
     */
    public Category findById(int id) throws SQLException {
        String sql = "SELECT id, code, name, description FROM categories WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Checks whether a category code already exists, optionally excluding a given id.
     */
    public boolean existsByCode(String code, Integer excludeId) throws SQLException {
        String sql = (excludeId == null)
                ? "SELECT 1 FROM categories WHERE code = ? LIMIT 1"
                : "SELECT 1 FROM categories WHERE code = ? AND id <> ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Counts textbooks belonging to the specified category.
     */
    public int countTextbooks(int categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM textbooks WHERE category_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * Inserts a new category.
     */
    public boolean insert(Category category) throws SQLException {
        String sql = "INSERT INTO categories (code, name, description) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getCode());
            ps.setString(2, category.getName());
            ps.setString(3, category.getDescription());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates an existing category.
     */
    public boolean update(Category category) throws SQLException {
        String sql = "UPDATE categories SET code = ?, name = ?, description = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category.getCode());
            ps.setString(2, category.getName());
            ps.setString(3, category.getDescription());
            ps.setInt(4, category.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a category by id.
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("name"),
                rs.getString("description")
        );
    }
}
