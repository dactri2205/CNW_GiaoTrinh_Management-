package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import model.bean.Category;
import model.bo.CategoryBO;

/**
 * Handles admin CRUD and search operations for subject categories (/categories).
 */
@WebServlet(urlPatterns = {"/categories"})
public class CategoryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final CategoryBO categoryBO = new CategoryBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) {
            action = "list";
        }

        try {
            switch (action) {
                case "create":
                    request.setAttribute("formMode", "create");
                    request.getRequestDispatcher("/views/category/form.jsp").forward(request, response);
                    break;
                case "edit":
                    showEditForm(request, response);
                    break;
                default:
                    showList(request, response);
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi truy vấn danh mục môn học", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        try {
            switch (action) {
                case "create":
                    handleCreate(request, response);
                    break;
                case "edit":
                    handleEdit(request, response);
                    break;
                case "delete":
                    handleDelete(request, response);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/categories");
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý danh mục môn học", e);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String keyword = request.getParameter("keyword");
        List<Category> categories = categoryBO.getAll(keyword);
        request.setAttribute("categories", categories);
        request.setAttribute("keyword", keyword != null ? keyword : "");
        request.getRequestDispatcher("/views/category/list.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = parseId(request.getParameter("id"));
        Category category = (id > 0) ? categoryBO.getById(id) : null;
        if (category == null) {
            request.getSession().setAttribute("flashError", "Không tìm thấy danh mục cần chỉnh sửa.");
            response.sendRedirect(request.getContextPath() + "/categories");
            return;
        }
        request.setAttribute("formMode", "edit");
        request.setAttribute("category", category);
        request.getRequestDispatcher("/views/category/form.jsp").forward(request, response);
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String code = request.getParameter("code");
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        String error = categoryBO.create(code, name, description);
        if (error != null) {
            Category draft = new Category(0, code, name, description);
            request.setAttribute("error", error);
            request.setAttribute("formMode", "create");
            request.setAttribute("category", draft);
            request.getRequestDispatcher("/views/category/form.jsp").forward(request, response);
            return;
        }

        request.getSession().setAttribute("flashSuccess", "Thêm danh mục môn học thành công.");
        response.sendRedirect(request.getContextPath() + "/categories");
    }

    private void handleEdit(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = parseId(request.getParameter("id"));
        String code = request.getParameter("code");
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        String error = categoryBO.update(id, code, name, description);
        if (error != null) {
            Category draft = new Category(id, code, name, description);
            request.setAttribute("error", error);
            request.setAttribute("formMode", "edit");
            request.setAttribute("category", draft);
            request.getRequestDispatcher("/views/category/form.jsp").forward(request, response);
            return;
        }

        request.getSession().setAttribute("flashSuccess", "Cập nhật danh mục môn học thành công.");
        response.sendRedirect(request.getContextPath() + "/categories");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        int id = parseId(request.getParameter("id"));
        String error = categoryBO.delete(id);
        if (error != null) {
            request.getSession().setAttribute("flashError", error);
        } else {
            request.getSession().setAttribute("flashSuccess", "Đã xóa danh mục môn học.");
        }
        response.sendRedirect(request.getContextPath() + "/categories");
    }

    private int parseId(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
