package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import model.bean.User;
import model.bo.UserBO;

/**
 * Handles user profile (/profile) and admin user management (/users).
 */
@WebServlet(urlPatterns = {"/profile", "/users"})
public class UserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/profile".equals(path)) {
            request.getRequestDispatcher("/views/user/profile.jsp").forward(request, response);
            return;
        }

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) {
            action = "list";
        }

        try {
            switch (action) {
                case "create":
                    request.setAttribute("formMode", "create");
                    request.getRequestDispatcher("/views/user/form.jsp").forward(request, response);
                    break;
                case "edit":
                    showEditForm(request, response);
                    break;
                default:
                    showUserList(request, response);
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi truy vấn danh sách người dùng", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String path = request.getServletPath();
        try {
            if ("/profile".equals(path)) {
                handleProfilePost(request, response, session, currentUser);
                return;
            }

            String action = request.getParameter("action");
            if (action == null) {
                action = "";
            }
            switch (action) {
                case "create":
                    handleAdminCreate(request, response);
                    break;
                case "edit":
                    handleAdminEdit(request, response, currentUser);
                    break;
                case "toggleStatus":
                    handleToggleStatus(request, response, currentUser);
                    break;
                case "delete":
                    handleAdminDelete(request, response, currentUser);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/users");
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý thông tin người dùng", e);
        }
    }

    private void handleProfilePost(HttpServletRequest request, HttpServletResponse response,
                                   HttpSession session, User currentUser)
            throws SQLException, ServletException, IOException {
        String action = request.getParameter("action");
        if ("changePassword".equals(action)) {
            String oldPassword = request.getParameter("oldPassword");
            String newPassword = request.getParameter("newPassword");
            String confirmPassword = request.getParameter("confirmPassword");

            String error = userBO.changePassword(currentUser, oldPassword, newPassword, confirmPassword);
            if (error != null) {
                request.setAttribute("passwordError", error);
                request.getRequestDispatcher("/views/user/profile.jsp").forward(request, response);
                return;
            }
            session.setAttribute("flashSuccess", "Đổi mật khẩu thành công.");
        } else {
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");

            String error = userBO.updateProfile(currentUser, fullName, email);
            if (error != null) {
                request.setAttribute("profileError", error);
                request.getRequestDispatcher("/views/user/profile.jsp").forward(request, response);
                return;
            }
            session.setAttribute("currentUser", currentUser);
            session.setAttribute("flashSuccess", "Cập nhật hồ sơ cá nhân thành công.");
        }
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private void showUserList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String roleFilter = request.getParameter("role");
        List<User> users = userBO.getAllUsers(keyword, roleFilter);

        request.setAttribute("users", users);
        request.setAttribute("keyword", keyword != null ? keyword : "");
        request.setAttribute("roleFilter", roleFilter != null ? roleFilter : "");
        request.getRequestDispatcher("/views/user/list.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = parseInt(request.getParameter("id"), -1);
        User user = (id > 0) ? userBO.getById(id) : null;
        if (user == null) {
            request.getSession().setAttribute("flashError", "Không tìm thấy người dùng cần chỉnh sửa.");
            response.sendRedirect(request.getContextPath() + "/users");
            return;
        }
        request.setAttribute("formMode", "edit");
        request.setAttribute("targetUser", user);
        request.getRequestDispatcher("/views/user/form.jsp").forward(request, response);
    }

    private void handleAdminCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String role = request.getParameter("role");
        int status = parseInt(request.getParameter("status"), 1);

        String error = userBO.createByAdmin(username, password, fullName, email, role, status);
        if (error != null) {
            User draft = new User();
            draft.setUsername(username);
            draft.setFullName(fullName);
            draft.setEmail(email);
            draft.setRole(role);
            draft.setStatus(status);
            request.setAttribute("error", error);
            request.setAttribute("formMode", "create");
            request.setAttribute("targetUser", draft);
            request.getRequestDispatcher("/views/user/form.jsp").forward(request, response);
            return;
        }

        request.getSession().setAttribute("flashSuccess", "Thêm người dùng mới thành công.");
        response.sendRedirect(request.getContextPath() + "/users");
    }

    private void handleAdminEdit(HttpServletRequest request, HttpServletResponse response, User currentAdmin)
            throws SQLException, ServletException, IOException {
        int id = parseInt(request.getParameter("id"), -1);
        String username = request.getParameter("username");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String role = request.getParameter("role");
        int status = parseInt(request.getParameter("status"), 1);
        String newPassword = request.getParameter("password");

        String error = userBO.updateByAdmin(currentAdmin, id, fullName, email, role, status, newPassword);
        if (error != null) {
            User draft = new User();
            draft.setId(id);
            draft.setUsername(username);
            draft.setFullName(fullName);
            draft.setEmail(email);
            draft.setRole(role);
            draft.setStatus(status);
            request.setAttribute("error", error);
            request.setAttribute("formMode", "edit");
            request.setAttribute("targetUser", draft);
            request.getRequestDispatcher("/views/user/form.jsp").forward(request, response);
            return;
        }

        request.getSession().setAttribute("flashSuccess", "Cập nhật thông tin người dùng thành công.");
        response.sendRedirect(request.getContextPath() + "/users");
    }

    private void handleToggleStatus(HttpServletRequest request, HttpServletResponse response, User currentAdmin)
            throws SQLException, IOException {
        int id = parseInt(request.getParameter("id"), -1);
        String error = userBO.toggleStatus(currentAdmin, id);
        if (error != null) {
            request.getSession().setAttribute("flashError", error);
        } else {
            request.getSession().setAttribute("flashSuccess", "Đã cập nhật trạng thái tài khoản.");
        }
        response.sendRedirect(request.getContextPath() + "/users");
    }

    private void handleAdminDelete(HttpServletRequest request, HttpServletResponse response, User currentAdmin)
            throws SQLException, IOException {
        int id = parseInt(request.getParameter("id"), -1);
        String error = userBO.deleteByAdmin(currentAdmin, id);
        if (error != null) {
            request.getSession().setAttribute("flashError", error);
        } else {
            request.getSession().setAttribute("flashSuccess", "Đã xóa tài khoản người dùng.");
        }
        response.sendRedirect(request.getContextPath() + "/users");
    }

    private int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
