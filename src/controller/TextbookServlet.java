package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import model.bean.Category;
import model.bean.Textbook;
import model.bean.User;
import model.bo.CategoryBO;
import model.bo.TextbookBO;
import model.dao.BookmarkDAO;

/**
 * Handles all textbook browsing, search, upload, download, personal management, and admin moderation.
 */
@WebServlet(urlPatterns = {"/textbooks", "/home"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 25 * 1024 * 1024,
        maxRequestSize = 32 * 1024 * 1024
)
public class TextbookServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int PUBLIC_PAGE_SIZE = 9;
    private static final int TABLE_PAGE_SIZE = 10;

    private final TextbookBO textbookBO = new TextbookBO();
    private final CategoryBO categoryBO = new CategoryBO();
    private final BookmarkDAO bookmarkDAO = new BookmarkDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null || action.trim().isEmpty()) {
            action = "list";
        }

        try {
            switch (action) {
                case "detail":
                    showDetail(request, response);
                    break;
                case "download":
                    handleDownload(request, response);
                    break;
                case "cover":
                    handleCover(request, response);
                    break;
                case "my":
                    showMyTextbooks(request, response);
                    break;
                case "create":
                    showCreateForm(request, response);
                    break;
                case "edit":
                    showEditForm(request, response);
                    break;
                case "adminList":
                    showAdminList(request, response);
                    break;
                case "search":
                case "list":
                default:
                    showPublicList(request, response);
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi truy vấn dữ liệu giáo trình", e);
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
                case "approve":
                    handleApprove(request, response);
                    break;
                case "reject":
                    handleReject(request, response);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
                    break;
            }
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý nghiệp vụ giáo trình", e);
        }
    }

    private void showPublicList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String keyword = trimParam(request.getParameter("keyword"));
        Integer categoryId = parsePositiveInt(request.getParameter("categoryId"));
        Integer publishYear = parsePositiveInt(request.getParameter("publishYear"));
        int page = parsePage(request.getParameter("page"));

        int totalItems = textbookBO.countPublicTextbooks(keyword, categoryId, publishYear);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / PUBLIC_PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        List<Textbook> textbooks = textbookBO.getPublicTextbooks(
                keyword, categoryId, publishYear, page, PUBLIC_PAGE_SIZE);
        List<Category> categories = categoryBO.getAll(null);
        List<Integer> publishYears = textbookBO.getDistinctPublishYears(true);

        request.setAttribute("textbooks", textbooks);
        request.setAttribute("categories", categories);
        request.setAttribute("publishYears", publishYears);
        request.setAttribute("keyword", keyword != null ? keyword : "");
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedPublishYear", publishYear);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.getRequestDispatcher("/views/textbook/list.jsp").forward(request, response);
    }

    private void showDetail(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlashError(request, "Mã giáo trình không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        Textbook tb = textbookBO.getById(id);
        if (tb == null) {
            setFlashError(request, "Không tìm thấy giáo trình yêu cầu.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        User currentUser = getCurrentUser(request);
        if (!textbookBO.canView(tb, currentUser)) {
            forwardForbidden(request, response);
            return;
        }

        boolean isBookmarked = false;
        if (currentUser != null && TextbookBO.STATUS_APPROVED.equals(tb.getStatus())) {
            isBookmarked = bookmarkDAO.exists(currentUser.getId(), tb.getId());
        }

        request.setAttribute("textbook", tb);
        request.setAttribute("isBookmarked", isBookmarked);
        request.getRequestDispatcher("/views/textbook/detail.jsp").forward(request, response);
    }

    private void handleDownload(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid textbook id");
            return;
        }

        Textbook tb = textbookBO.getById(id);
        if (tb == null) {
            setFlashError(request, "Không tìm thấy giáo trình.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        if (!textbookBO.canView(tb, currentUser)) {
            forwardForbidden(request, response);
            return;
        }

        // Unapproved documents remain private even to their contributors. Only admins
        // may inspect them before moderation; regular users can download approved items.
        if (!currentUser.isAdmin() && !TextbookBO.STATUS_APPROVED.equals(tb.getStatus())) {
            forwardForbidden(request, response);
            return;
        }

        Path filePath = textbookBO.resolveStoredFile(getUploadRoot(), tb.getFileUrl());
        if (filePath == null || !Files.isRegularFile(filePath)) {
            setFlashError(request, "Tệp tài liệu vật lý chưa được tải lên máy chủ ("
                    + (tb.getFileUrl() != null ? tb.getFileUrl() : "") + ").");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=detail&id=" + tb.getId());
            return;
        }

        boolean inline = "true".equalsIgnoreCase(request.getParameter("inline"));
        if (inline && !TextbookBO.isPdf(tb.getFileUrl())) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Only PDF files can be viewed inline");
            return;
        }
        String storedName = filePath.getFileName().toString();
        String ext = storedName.contains(".") ? storedName.substring(storedName.lastIndexOf('.')) : "";
        String downloadName = buildSafeDownloadName(tb.getCode(), tb.getTitle(), ext);

        response.setContentType(TextbookBO.getContentType(storedName));
        response.setContentLengthLong(Files.size(filePath));

        String dispositionType = inline ? "inline" : "attachment";
        String encodedName = URLEncoder.encode(downloadName, StandardCharsets.UTF_8).replace("+", "%20");
        String asciiFallback = (tb.getCode() != null ? tb.getCode() : "textbook") + ext;
        response.setHeader("Content-Disposition",
                dispositionType + "; filename=\"" + asciiFallback + "\"; filename*=UTF-8''" + encodedName);

        streamFile(filePath, response);
    }

    private void handleCover(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Textbook tb = textbookBO.getById(id);
        if (tb == null || !textbookBO.canView(tb, getCurrentUser(request))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Path coverPath = textbookBO.resolveStoredFile(getUploadRoot(), tb.getCoverImage());
        if (coverPath == null || !Files.isRegularFile(coverPath)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(TextbookBO.getContentType(coverPath.getFileName().toString()));
        response.setContentLengthLong(Files.size(coverPath));
        if (TextbookBO.STATUS_APPROVED.equals(tb.getStatus())) {
            response.setHeader("Cache-Control", "public, max-age=3600");
        } else {
            response.setHeader("Cache-Control", "private, no-store");
        }
        streamFile(coverPath, response);
    }

    private void showMyTextbooks(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String status = trimParam(request.getParameter("status"));
        int page = parsePage(request.getParameter("page"));
        int totalItems = textbookBO.countMyTextbooks(currentUser.getId(), status);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / TABLE_PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        List<Textbook> textbooks = textbookBO.getMyTextbooks(
                currentUser.getId(), status, page, TABLE_PAGE_SIZE);

        request.setAttribute("textbooks", textbooks);
        request.setAttribute("selectedStatus", status != null ? status.toUpperCase() : "");
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.getRequestDispatcher("/views/textbook/my-textbooks.jsp").forward(request, response);
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        if (getCurrentUser(request) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.setAttribute("formMode", "create");
        request.setAttribute("categories", categoryBO.getAll(null));
        request.getRequestDispatcher("/views/textbook/form.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlashError(request, "Mã giáo trình không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        Textbook tb = textbookBO.getById(id);
        if (tb == null) {
            setFlashError(request, "Không tìm thấy giáo trình cần chỉnh sửa.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        if (!textbookBO.canEdit(tb, currentUser)) {
            forwardForbidden(request, response);
            return;
        }

        request.setAttribute("formMode", "edit");
        request.setAttribute("textbook", tb);
        request.setAttribute("categories", categoryBO.getAll(null));
        request.getRequestDispatcher("/views/textbook/form.jsp").forward(request, response);
    }

    private void showAdminList(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null || !currentUser.isAdmin()) {
            forwardForbidden(request, response);
            return;
        }

        String keyword = trimParam(request.getParameter("keyword"));
        Integer categoryId = parsePositiveInt(request.getParameter("categoryId"));
        Integer publishYear = parsePositiveInt(request.getParameter("publishYear"));
        String status = trimParam(request.getParameter("status"));
        int page = parsePage(request.getParameter("page"));

        int totalItems = textbookBO.countAdminTextbooks(keyword, categoryId, publishYear, status);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalItems / TABLE_PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        List<Textbook> textbooks = textbookBO.getAdminTextbooks(
                keyword, categoryId, publishYear, status, page, TABLE_PAGE_SIZE);
        Map<String, Integer> statusCounts = textbookBO.getAdminStatusCounts();

        request.setAttribute("textbooks", textbooks);
        request.setAttribute("statusCounts", statusCounts);
        request.setAttribute("categories", categoryBO.getAll(null));
        request.setAttribute("publishYears", textbookBO.getDistinctPublishYears(false));
        request.setAttribute("keyword", keyword != null ? keyword : "");
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedPublishYear", publishYear);
        request.setAttribute("selectedStatus", status != null ? status.toUpperCase() : "");
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalItems", totalItems);
        request.getRequestDispatcher("/views/textbook/admin-list.jsp").forward(request, response);
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Textbook formTb = extractFormFields(request);
        String error;
        try {
            Part documentPart = request.getPart("documentFile");
            Part coverPart = request.getPart("coverFile");
            error = textbookBO.create(formTb, currentUser, documentPart, coverPart, getUploadRoot());
        } catch (IllegalStateException e) {
            error = "Dung lượng tệp vượt quá giới hạn cho phép (tối đa 25 MB cho tài liệu).";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("formMode", "create");
            request.setAttribute("textbook", formTb);
            request.setAttribute("categories", categoryBO.getAll(null));
            request.getRequestDispatcher("/views/textbook/form.jsp").forward(request, response);
            return;
        }

        if (currentUser.isAdmin()) {
            setFlashSuccess(request, "Đã thêm và xuất bản giáo trình " + formTb.getCode() + " thành công.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=adminList");
        } else {
            setFlashSuccess(request, "Đã gửi giáo trình " + formTb.getCode() + " thành công. Vui lòng chờ quản trị viên duyệt.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=my");
        }
    }

    private void handleEdit(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlashError(request, "Mã giáo trình không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        Textbook existing = textbookBO.getById(id);
        if (existing == null) {
            setFlashError(request, "Không tìm thấy giáo trình cần cập nhật.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        if (!textbookBO.canEdit(existing, currentUser)) {
            forwardForbidden(request, response);
            return;
        }

        Textbook formTb = extractFormFields(request);
        formTb.setId(existing.getId());
        formTb.setCode(existing.getCode());
        formTb.setFileUrl(existing.getFileUrl());
        formTb.setCoverImage(existing.getCoverImage());
        formTb.setStatus(existing.getStatus());
        formTb.setRejectReason(existing.getRejectReason());

        String error;
        try {
            Part documentPart = request.getPart("documentFile");
            Part coverPart = request.getPart("coverFile");
            error = textbookBO.update(existing, formTb, currentUser, documentPart, coverPart, getUploadRoot());
        } catch (IllegalStateException e) {
            error = "Dung lượng tệp vượt quá giới hạn cho phép (tối đa 25 MB cho tài liệu).";
        }

        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("formMode", "edit");
            request.setAttribute("textbook", formTb);
            request.setAttribute("categories", categoryBO.getAll(null));
            request.getRequestDispatcher("/views/textbook/form.jsp").forward(request, response);
            return;
        }

        if (currentUser.isAdmin()) {
            setFlashSuccess(request, "Đã cập nhật giáo trình " + existing.getCode() + " thành công.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=adminList");
        } else {
            setFlashSuccess(request, "Đã cập nhật và nộp duyệt lại giáo trình " + existing.getCode() + ".");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=my");
        }
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlashError(request, "Mã giáo trình không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=list");
            return;
        }

        Textbook existing = textbookBO.getById(id);
        if (existing == null) {
            setFlashError(request, "Giáo trình không tồn tại hoặc đã bị xóa.");
            redirectAfterDelete(request, response, currentUser);
            return;
        }

        if (!textbookBO.canDelete(existing, currentUser)) {
            forwardForbidden(request, response);
            return;
        }

        String error = textbookBO.delete(existing, currentUser, getUploadRoot());
        if (error != null) {
            setFlashError(request, error);
        } else {
            setFlashSuccess(request, "Đã xóa giáo trình " + existing.getCode() + " thành công.");
        }
        redirectAfterDelete(request, response, currentUser);
    }

    private void handleApprove(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null || !currentUser.isAdmin()) {
            forwardForbidden(request, response);
            return;
        }

        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlashError(request, "Mã giáo trình không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=adminList");
            return;
        }

        String error = textbookBO.approve(id);
        if (error != null) {
            setFlashError(request, error);
        } else {
            setFlashSuccess(request, "Đã phê duyệt giáo trình và hiển thị công khai.");
        }
        redirectAfterModeration(request, response, id);
    }

    private void handleReject(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        User currentUser = getCurrentUser(request);
        if (currentUser == null || !currentUser.isAdmin()) {
            forwardForbidden(request, response);
            return;
        }

        Integer id = parsePositiveInt(request.getParameter("id"));
        if (id == null) {
            setFlashError(request, "Mã giáo trình không hợp lệ.");
            response.sendRedirect(request.getContextPath() + "/textbooks?action=adminList");
            return;
        }

        String rejectReason = request.getParameter("rejectReason");
        String error = textbookBO.reject(id, rejectReason);
        if (error != null) {
            setFlashError(request, error);
        } else {
            setFlashSuccess(request, "Đã từ chối giáo trình kèm lý do phản hồi.");
        }
        redirectAfterModeration(request, response, id);
    }

    private Textbook extractFormFields(HttpServletRequest request) {
        Textbook tb = new Textbook();
        tb.setTitle(request.getParameter("title"));
        tb.setAuthor(request.getParameter("author"));
        tb.setPublisher(request.getParameter("publisher"));
        tb.setPublishYear(parsePositiveInt(request.getParameter("publishYear")));
        tb.setIsbn(request.getParameter("isbn"));
        Integer catId = parsePositiveInt(request.getParameter("categoryId"));
        tb.setCategoryId(catId != null ? catId : 0);
        tb.setDescription(request.getParameter("description"));
        return tb;
    }

    private Path getUploadRoot() {
        String realPath = getServletContext().getRealPath("/WEB-INF/uploads");
        if (realPath != null && !realPath.trim().isEmpty()) {
            return Paths.get(realPath);
        }
        return Paths.get(System.getProperty("java.io.tmpdir"), "cnw_giaotrinh_uploads");
    }

    private void streamFile(Path filePath, HttpServletResponse response) throws IOException {
        byte[] buffer = new byte[8192];
        try (InputStream in = Files.newInputStream(filePath);
             OutputStream out = response.getOutputStream()) {
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
        }
    }

    private String buildSafeDownloadName(String code, String title, String ext) {
        String base = (code != null && !code.isEmpty()) ? code + " - " + title : title;
        if (base == null || base.trim().isEmpty()) {
            base = "giaotrinh";
        }
        String sanitized = base.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        return sanitized + ext;
    }

    private void redirectAfterDelete(HttpServletRequest request, HttpServletResponse response, User currentUser)
            throws IOException {
        String redirect = request.getParameter("redirect");
        if ("adminList".equals(redirect) && currentUser.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/textbooks?action=adminList");
        } else if ("my".equals(redirect)) {
            response.sendRedirect(request.getContextPath() + "/textbooks?action=my");
        } else if (currentUser.isAdmin()) {
            response.sendRedirect(request.getContextPath() + "/textbooks?action=adminList");
        } else {
            response.sendRedirect(request.getContextPath() + "/textbooks?action=my");
        }
    }

    private void redirectAfterModeration(HttpServletRequest request, HttpServletResponse response, int id)
            throws IOException {
        String redirect = request.getParameter("redirect");
        if ("detail".equals(redirect)) {
            response.sendRedirect(request.getContextPath() + "/textbooks?action=detail&id=" + id);
        } else {
            response.sendRedirect(request.getContextPath() + "/textbooks?action=adminList");
        }
    }

    private void forwardForbidden(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/views/auth/403.jsp").forward(request, response);
    }

    private User getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return (session != null) ? (User) session.getAttribute("currentUser") : null;
    }

    private void setFlashSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashSuccess", message);
    }

    private void setFlashError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute("flashError", message);
    }

    private Integer parsePositiveInt(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parsePage(String raw) {
        Integer parsed = parsePositiveInt(raw);
        return parsed != null ? parsed : 1;
    }

    private String trimParam(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
