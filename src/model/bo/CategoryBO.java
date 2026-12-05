package model.bo;

import java.sql.SQLException;
import java.util.List;
import model.bean.Category;
import model.dao.CategoryDAO;

/**
 * Business Object handling subject/category management for admins.
 */
public class CategoryBO {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> getAll(String keyword) throws SQLException {
        return categoryDAO.findAll(keyword);
    }

    public Category getById(int id) throws SQLException {
        return categoryDAO.findById(id);
    }

    /**
     * Validates and creates a new category. Returns null on success or an error message.
     */
    public String create(String code, String name, String description) throws SQLException {
        String error = validate(code, name, null);
        if (error != null) {
            return error;
        }

        Category category = new Category();
        category.setCode(code.trim().toUpperCase());
        category.setName(name.trim());
        category.setDescription(description != null ? description.trim() : null);

        return categoryDAO.insert(category) ? null : "Thêm danh mục thất bại.";
    }

    /**
     * Validates and updates an existing category. Returns null on success or an error message.
     */
    public String update(int id, String code, String name, String description) throws SQLException {
        Category existing = categoryDAO.findById(id);
        if (existing == null) {
            return "Không tìm thấy danh mục cần cập nhật.";
        }

        String error = validate(code, name, id);
        if (error != null) {
            return error;
        }

        existing.setCode(code.trim().toUpperCase());
        existing.setName(name.trim());
        existing.setDescription(description != null ? description.trim() : null);

        return categoryDAO.update(existing) ? null : "Cập nhật danh mục thất bại.";
    }

    /**
     * Deletes a category only if no textbooks reference it.
     */
    public String delete(int id) throws SQLException {
        Category existing = categoryDAO.findById(id);
        if (existing == null) {
            return "Danh mục không tồn tại.";
        }
        int textbookCount = categoryDAO.countTextbooks(id);
        if (textbookCount > 0) {
            return "Không thể xóa danh mục \"" + existing.getName()
                    + "\" vì vẫn còn " + textbookCount + " giáo trình thuộc danh mục này.";
        }
        return categoryDAO.delete(id) ? null : "Xóa danh mục thất bại.";
    }

    private String validate(String code, String name, Integer excludeId) throws SQLException {
        if (isBlank(code) || isBlank(name)) {
            return "Mã danh mục và Tên danh mục không được để trống.";
        }
        String normalizedCode = code.trim().toUpperCase();
        String normalizedName = name.trim();

        if (normalizedCode.length() > 20 || !normalizedCode.matches("^[A-Z0-9_-]+$")) {
            return "Mã danh mục tối đa 20 ký tự, chỉ gồm chữ cái, số, gạch ngang (-) hoặc gạch dưới (_).";
        }
        if (normalizedName.length() > 150) {
            return "Tên danh mục không được vượt quá 150 ký tự.";
        }
        if (categoryDAO.existsByCode(normalizedCode, excludeId)) {
            return "Mã danh mục \"" + normalizedCode + "\" đã tồn tại.";
        }
        return null;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
