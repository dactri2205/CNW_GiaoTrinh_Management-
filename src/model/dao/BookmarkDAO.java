package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.bean.Bookmark;
import model.bean.Textbook;

/**
 * Data Access Object for the bookmarks table.
 */
public class BookmarkDAO {

    /**
     * Lists all bookmarks for a user with joined textbook and category details.
     */
    public List<Bookmark> findByUserId(int userId, String keyword) throws SQLException {
        List<Bookmark> list = new ArrayList<>();
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        StringBuilder sql = new StringBuilder(
                "SELECT b.id AS b_id, b.user_id, b.textbook_id, b.personal_note, b.saved_at, "
                + "t.code AS t_code, t.title, t.author, t.publish_year, t.status, t.file_url, "
                + "c.name AS category_name "
                + "FROM bookmarks b "
                + "JOIN textbooks t ON b.textbook_id = t.id "
                + "JOIN categories c ON t.category_id = c.id "
                + "WHERE b.user_id = ?");
        if (hasKeyword) {
            sql.append(" AND (t.title LIKE ? OR t.code LIKE ? OR t.author LIKE ? OR b.personal_note LIKE ?)");
        }
        sql.append(" ORDER BY b.saved_at DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, userId);
            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
                ps.setString(5, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Bookmark b = new Bookmark();
                    b.setId(rs.getInt("b_id"));
                    b.setUserId(rs.getInt("user_id"));
                    b.setTextbookId(rs.getInt("textbook_id"));
                    b.setPersonalNote(rs.getString("personal_note"));
                    b.setSavedAt(rs.getTimestamp("saved_at"));

                    Textbook t = new Textbook();
                    t.setId(rs.getInt("textbook_id"));
                    t.setCode(rs.getString("t_code"));
                    t.setTitle(rs.getString("title"));
                    t.setAuthor(rs.getString("author"));
                    int year = rs.getInt("publish_year");
                    t.setPublishYear(rs.wasNull() ? null : year);
                    t.setStatus(rs.getString("status"));
                    t.setFileUrl(rs.getString("file_url"));
                    t.setCategoryName(rs.getString("category_name"));

                    b.setTextbook(t);
                    list.add(b);
                }
            }
        }
        return list;
    }

    /**
     * Checks if a user has already bookmarked a given textbook.
     */
    public boolean exists(int userId, int textbookId) throws SQLException {
        String sql = "SELECT 1 FROM bookmarks WHERE user_id = ? AND textbook_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, textbookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Checks if a textbook exists and is APPROVED.
     */
    public boolean isApprovedTextbook(int textbookId) throws SQLException {
        String sql = "SELECT 1 FROM textbooks WHERE id = ? AND status = 'APPROVED' LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, textbookId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Inserts a new bookmark for the user.
     */
    public boolean insert(int userId, int textbookId, String personalNote) throws SQLException {
        String sql = "INSERT INTO bookmarks (user_id, textbook_id, personal_note) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, textbookId);
            ps.setString(3, personalNote);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates the personal note of a bookmark owned by the given user.
     */
    public boolean updateNote(int bookmarkId, int userId, String personalNote) throws SQLException {
        String sql = "UPDATE bookmarks SET personal_note = ? WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, personalNote);
            ps.setInt(2, bookmarkId);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Deletes a bookmark owned by the given user.
     */
    public boolean delete(int bookmarkId, int userId) throws SQLException {
        String sql = "DELETE FROM bookmarks WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookmarkId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
