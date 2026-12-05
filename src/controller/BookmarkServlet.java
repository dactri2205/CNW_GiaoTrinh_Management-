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
import model.bean.Bookmark;
import model.bean.User;
import model.bo.BookmarkBO;

/**
 * Handles personal textbook bookmark operations (/bookmarks) for logged-in users.
 */
@WebServlet(urlPatterns = {"/bookmarks"})
public class BookmarkServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final BookmarkBO bookmarkBO = new BookmarkBO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("add".equals(action)) {
                handleAdd(request, response, currentUser);
                return;
            }
            String keyword = request.getParameter("keyword");
            List<Bookmark> bookmarks = bookmarkBO.getMyBookmarks(currentUser.getId(), keyword);
            request.setAttribute("bookmarks", bookmarks);
            request.setAttribute("keyword", keyword != null ? keyword : "");
            request.getRequestDispatcher("/views/bookmark/list.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Lỗi truy vấn tủ sách cá nhân", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        try {
            switch (action) {
                case "add":
                    handleAdd(request, response, currentUser);
                    break;
                case "updateNote":
                    handleUpdateNote(request, response, currentUser);
                    break;
                case "delete":
                    handleDelete(request, response, currentUser);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/bookmarks");
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý tủ sách cá nhân", e);
        }
    }

    private void handleAdd(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws SQLException, IOException {
        int textbookId = parseInt(request.getParameter("textbookId"), -1);
        String personalNote = request.getParameter("personalNote");
        String error = bookmarkBO.addBookmark(currentUser.getId(), textbookId, personalNote);

        HttpSession session = request.getSession();
        if (error != null) {
            session.setAttribute("flashError", error);
        } else {
            session.setAttribute("flashSuccess", "Đã lưu giáo trình vào tủ sách cá nhân.");
        }

        String redirect = request.getParameter("redirect");
        if ("detail".equals(redirect) && textbookId > 0) {
            response.sendRedirect(request.getContextPath() + "/textbooks?action=detail&id=" + textbookId);
        } else {
            response.sendRedirect(request.getContextPath() + "/bookmarks");
        }
    }

    private void handleUpdateNote(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws SQLException, IOException {
        int bookmarkId = parseInt(request.getParameter("id"), -1);
        String personalNote = request.getParameter("personalNote");
        String error = bookmarkBO.updateNote(bookmarkId, currentUser.getId(), personalNote);

        HttpSession session = request.getSession();
        if (error != null) {
            session.setAttribute("flashError", error);
        } else {
            session.setAttribute("flashSuccess", "Đã cập nhật ghi chú cá nhân.");
        }
        response.sendRedirect(request.getContextPath() + "/bookmarks");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws SQLException, IOException {
        int bookmarkId = parseInt(request.getParameter("id"), -1);
        String error = bookmarkBO.removeBookmark(bookmarkId, currentUser.getId());

        HttpSession session = request.getSession();
        if (error != null) {
            session.setAttribute("flashError", error);
        } else {
            session.setAttribute("flashSuccess", "Đã xóa giáo trình khỏi tủ sách cá nhân.");
        }
        response.sendRedirect(request.getContextPath() + "/bookmarks");
    }

    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute("currentUser") : null;
    }

    private int parseInt(String raw, int fallback) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
