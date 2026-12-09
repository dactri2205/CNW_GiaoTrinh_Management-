package model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import model.bean.Textbook;

/**
 * Data Access Object for the textbooks table.
 */
public class TextbookDAO {

    private static final String BASE_SELECT =
            "SELECT t.id, t.code, t.title, t.author, t.publisher, t.publish_year, t.isbn, "
            + "t.category_id, t.description, t.file_url, t.cover_image, t.status, "
            + "t.reject_reason, t.created_by, t.created_at, t.updated_at, "
            + "c.name AS category_name, u.full_name AS creator_name "
            + "FROM textbooks t "
            + "JOIN categories c ON t.category_id = c.id "
            + "JOIN users u ON t.created_by = u.id ";

    /**
     * Finds a single textbook by id, including joined category and creator names.
     */
    public Textbook findById(int id) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.id = ?";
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
     * Searches textbooks with multi-criteria filters and pagination.
     */
    public List<Textbook> search(String keyword, Integer categoryId, Integer publishYear,
                                 String status, Integer createdBy, boolean adminOrder,
                                 int offset, int limit) throws SQLException {
        List<Textbook> list = new ArrayList<>();
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1");
        appendFilters(sql, params, keyword, categoryId, publishYear, status, createdBy);

        if (adminOrder) {
            sql.append(" ORDER BY FIELD(t.status, 'PENDING', 'REJECTED', 'APPROVED'), t.created_at DESC");
        } else {
            sql.append(" ORDER BY t.created_at DESC");
        }
        sql.append(" LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Counts textbooks matching the given filter criteria.
     */
    public int count(String keyword, Integer categoryId, Integer publishYear,
                     String status, Integer createdBy) throws SQLException {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM textbooks t WHERE 1=1");
        appendFilters(sql, params, keyword, categoryId, publishYear, status, createdBy);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            bindParameters(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    /**
     * Counts textbooks grouped by moderation status for admin dashboard tabs.
     */
    public Map<String, Integer> countByStatus() throws SQLException {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("PENDING", 0);
        counts.put("APPROVED", 0);
        counts.put("REJECTED", 0);

        String sql = "SELECT status, COUNT(*) AS total FROM textbooks GROUP BY status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                counts.put(rs.getString("status"), rs.getInt("total"));
            }
        }
        return counts;
    }

    /**
     * Returns distinct publish years sorted descending for filter dropdowns.
     */
    public List<Integer> findDistinctPublishYears(boolean approvedOnly) throws SQLException {
        List<Integer> years = new ArrayList<>();
        String sql = approvedOnly
                ? "SELECT DISTINCT publish_year FROM textbooks WHERE publish_year IS NOT NULL "
                  + "AND status = 'APPROVED' ORDER BY publish_year DESC"
                : "SELECT DISTINCT publish_year FROM textbooks WHERE publish_year IS NOT NULL "
                  + "ORDER BY publish_year DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                years.add(rs.getInt("publish_year"));
            }
        }
        return years;
    }

    /**
     * Inserts a new textbook and automatically generates its GT-xxxx code from the new ID.
     */
    public int insert(Textbook textbook) throws SQLException {
        String tempCode = "TMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        String insertSql = "INSERT INTO textbooks "
                + "(code, title, author, publisher, publish_year, isbn, category_id, "
                + "description, file_url, cover_image, status, reject_reason, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String updateCodeSql = "UPDATE textbooks SET code = ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int generatedId = -1;
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, tempCode);
                ps.setString(2, textbook.getTitle());
                ps.setString(3, textbook.getAuthor());
                ps.setString(4, textbook.getPublisher());
                if (textbook.getPublishYear() != null) {
                    ps.setInt(5, textbook.getPublishYear());
                } else {
                    ps.setNull(5, Types.INTEGER);
                }
                ps.setString(6, textbook.getIsbn());
                ps.setInt(7, textbook.getCategoryId());
                ps.setString(8, textbook.getDescription());
                ps.setString(9, textbook.getFileUrl());
                ps.setString(10, textbook.getCoverImage());
                ps.setString(11, textbook.getStatus());
                ps.setString(12, textbook.getRejectReason());
                ps.setInt(13, textbook.getCreatedBy());

                int affected = ps.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return -1;
                }
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getInt(1);
                    }
                }
            }

            if (generatedId <= 0) {
                conn.rollback();
                return -1;
            }

            String generatedCode = String.format("GT-%04d", generatedId);
            try (PreparedStatement psCode = conn.prepareStatement(updateCodeSql)) {
                psCode.setString(1, generatedCode);
                psCode.setInt(2, generatedId);
                psCode.executeUpdate();
            }

            conn.commit();
            textbook.setId(generatedId);
            textbook.setCode(generatedCode);
            return generatedId;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Updates an existing textbook's metadata, files, and status.
     */
    public boolean update(Textbook textbook) throws SQLException {
        String sql = "UPDATE textbooks SET title = ?, author = ?, publisher = ?, publish_year = ?, "
                + "isbn = ?, category_id = ?, description = ?, file_url = ?, cover_image = ?, "
                + "status = ?, reject_reason = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, textbook.getTitle());
            ps.setString(2, textbook.getAuthor());
            ps.setString(3, textbook.getPublisher());
            if (textbook.getPublishYear() != null) {
                ps.setInt(4, textbook.getPublishYear());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setString(5, textbook.getIsbn());
            ps.setInt(6, textbook.getCategoryId());
            ps.setString(7, textbook.getDescription());
            ps.setString(8, textbook.getFileUrl());
            ps.setString(9, textbook.getCoverImage());
            ps.setString(10, textbook.getStatus());
            ps.setString(11, textbook.getRejectReason());
            ps.setInt(12, textbook.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Updates only the moderation status and rejection reason of a textbook.
     */
    public boolean updateStatus(int id, String status, String rejectReason) throws SQLException {
        String sql = "UPDATE textbooks SET status = ?, reject_reason = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, rejectReason);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Permanently deletes a textbook by id.
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM textbooks WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private void appendFilters(StringBuilder sql, List<Object> params, String keyword,
                               Integer categoryId, Integer publishYear,
                               String status, Integer createdBy) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (t.title LIKE ? OR t.code LIKE ? OR t.author LIKE ? OR t.isbn LIKE ?)");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append(" AND t.category_id = ?");
            params.add(categoryId);
        }
        if (publishYear != null && publishYear > 0) {
            sql.append(" AND t.publish_year = ?");
            params.add(publishYear);
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append(" AND t.status = ?");
            params.add(status.trim().toUpperCase());
        }
        if (createdBy != null && createdBy > 0) {
            sql.append(" AND t.created_by = ?");
            params.add(createdBy);
        }
    }

    private void bindParameters(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private Textbook mapRow(ResultSet rs) throws SQLException {
        Textbook tb = new Textbook();
        tb.setId(rs.getInt("id"));
        tb.setCode(rs.getString("code"));
        tb.setTitle(rs.getString("title"));
        tb.setAuthor(rs.getString("author"));
        tb.setPublisher(rs.getString("publisher"));
        int year = rs.getInt("publish_year");
        tb.setPublishYear(rs.wasNull() ? null : year);
        tb.setIsbn(rs.getString("isbn"));
        tb.setCategoryId(rs.getInt("category_id"));
        tb.setDescription(rs.getString("description"));
        tb.setFileUrl(rs.getString("file_url"));
        tb.setCoverImage(rs.getString("cover_image"));
        tb.setStatus(rs.getString("status"));
        tb.setRejectReason(rs.getString("reject_reason"));
        tb.setCreatedBy(rs.getInt("created_by"));
        tb.setCreatedAt(rs.getTimestamp("created_at"));
        tb.setUpdatedAt(rs.getTimestamp("updated_at"));
        tb.setCategoryName(rs.getString("category_name"));
        tb.setCreatorName(rs.getString("creator_name"));
        return tb;
    }
}
