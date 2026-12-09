package model.bo;

import java.sql.SQLException;
import java.util.List;
import model.bean.Bookmark;
import model.dao.BookmarkDAO;

/**
 * Business Object handling personal textbook bookmarks and study notes.
 */
public class BookmarkBO {

    private final BookmarkDAO bookmarkDAO = new BookmarkDAO();

    public List<Bookmark> getMyBookmarks(int userId, String keyword) throws SQLException {
        return bookmarkDAO.findByUserId(userId, keyword);
    }

    /**
     * Adds an approved textbook to the user's personal bookmarks.
     */
    public String addBookmark(int userId, int textbookId, String personalNote) throws SQLException {
        if (textbookId <= 0 || !bookmarkDAO.isApprovedTextbook(textbookId)) {
            return "Giáo trình không tồn tại hoặc chưa được duyệt.";
        }
        if (bookmarkDAO.exists(userId, textbookId)) {
            return "Giáo trình này đã có trong tủ sách cá nhân của bạn.";
        }
        String note = normalizeNote(personalNote);
        if (note != null && note.length() > 500) {
            return "Ghi chú cá nhân không được vượt quá 500 ký tự.";
        }
        return bookmarkDAO.insert(userId, textbookId, note)
                ? null
                : "Không thể lưu giáo trình vào tủ sách.";
    }

    /**
     * Updates a user's personal note on their own bookmark.
     */
    public String updateNote(int bookmarkId, int userId, String personalNote) throws SQLException {
        if (bookmarkId <= 0) {
            return "Mục tủ sách không hợp lệ.";
        }
        String note = normalizeNote(personalNote);
        if (note != null && note.length() > 500) {
            return "Ghi chú cá nhân không được vượt quá 500 ký tự.";
        }
        return bookmarkDAO.updateNote(bookmarkId, userId, note)
                ? null
                : "Không tìm thấy mục cần cập nhật hoặc bạn không có quyền.";
    }

    /**
     * Removes a bookmark owned by the user.
     */
    public String removeBookmark(int bookmarkId, int userId) throws SQLException {
        if (bookmarkId <= 0) {
            return "Mục tủ sách không hợp lệ.";
        }
        return bookmarkDAO.delete(bookmarkId, userId)
                ? null
                : "Không tìm thấy mục cần xóa hoặc bạn không có quyền.";
    }

    private String normalizeNote(String note) {
        if (note == null) {
            return null;
        }
        String trimmed = note.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
