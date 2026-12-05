package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import model.bean.User;
import model.bo.UserBO;

/**
 * Handles user profile (/profile) and will be extended for admin user management (/users).
 */
@WebServlet(urlPatterns = {"/profile"})
public class UserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserBO userBO = new UserBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/user/profile.jsp").forward(request, response);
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

        String action = request.getParameter("action");
        try {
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
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật thông tin người dùng", e);
        }
    }
}
