package model.bo;

import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.Year;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import model.bean.Textbook;
import model.bean.User;
import model.dao.CategoryDAO;
import model.dao.TextbookDAO;

/**
 * Business Object handling textbook validation, moderation workflow, permissions, and file storage.
 */
public class TextbookBO {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    public static final long MAX_DOCUMENT_SIZE = 25L * 1024 * 1024; // 25 MB
    public static final long MAX_COVER_SIZE = 5L * 1024 * 1024;     // 5 MB

    private static final Set<String> ALLOWED_DOC_EXTS = new HashSet<>(
            Arrays.asList(".pdf", ".docx", ".pptx"));
    private static final Set<String> ALLOWED_COVER_EXTS = new HashSet<>(
            Arrays.asList(".jpg", ".jpeg", ".png", ".webp"));

    private final TextbookDAO textbookDAO = new TextbookDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public Textbook getById(int id) throws SQLException {
        return textbookDAO.findById(id);
    }

    public List<Textbook> getPublicTextbooks(String keyword, Integer categoryId, Integer publishYear,
                                             int page, int pageSize) throws SQLException {
        int offset = Math.max(0, (page - 1) * pageSize);
        return textbookDAO.search(keyword, categoryId, publishYear, STATUS_APPROVED,
                null, false, offset, pageSize);
    }

    public int countPublicTextbooks(String keyword, Integer categoryId, Integer publishYear)
            throws SQLException {
        return textbookDAO.count(keyword, categoryId, publishYear, STATUS_APPROVED, null);
    }

    public List<Textbook> getMyTextbooks(int userId, String status, int page, int pageSize)
            throws SQLException {
        int offset = Math.max(0, (page - 1) * pageSize);
        String normalizedStatus = normalizeStatusFilter(status);
        return textbookDAO.search(null, null, null, normalizedStatus, userId, false, offset, pageSize);
    }

    public int countMyTextbooks(int userId, String status) throws SQLException {
        return textbookDAO.count(null, null, null, normalizeStatusFilter(status), userId);
    }

    public List<Textbook> getAdminTextbooks(String keyword, Integer categoryId, Integer publishYear,
                                            String status, int page, int pageSize) throws SQLException {
        int offset = Math.max(0, (page - 1) * pageSize);
        return textbookDAO.search(keyword, categoryId, publishYear, normalizeStatusFilter(status),
                null, true, offset, pageSize);
    }

    public int countAdminTextbooks(String keyword, Integer categoryId, Integer publishYear, String status)
            throws SQLException {
        return textbookDAO.count(keyword, categoryId, publishYear, normalizeStatusFilter(status), null);
    }

    public Map<String, Integer> getAdminStatusCounts() throws SQLException {
        return textbookDAO.countByStatus();
    }

    public List<Integer> getDistinctPublishYears(boolean approvedOnly) throws SQLException {
        return textbookDAO.findDistinctPublishYears(approvedOnly);
    }

    public boolean canView(Textbook tb, User currentUser) {
        if (tb == null) {
            return false;
        }
        if (STATUS_APPROVED.equals(tb.getStatus())) {
            return true;
        }
        return currentUser != null
                && (currentUser.isAdmin() || tb.getCreatedBy() == currentUser.getId());
    }

    public boolean canEdit(Textbook tb, User currentUser) {
        if (tb == null || currentUser == null) {
            return false;
        }
        if (currentUser.isAdmin()) {
            return true;
        }
        return tb.getCreatedBy() == currentUser.getId()
                && STATUS_REJECTED.equals(tb.getStatus());
    }

    public boolean canDelete(Textbook tb, User currentUser) {
        if (tb == null || currentUser == null) {
            return false;
        }
        if (currentUser.isAdmin()) {
            return true;
        }
        return tb.getCreatedBy() == currentUser.getId()
                && (STATUS_PENDING.equals(tb.getStatus()) || STATUS_REJECTED.equals(tb.getStatus()));
    }

    /**
     * Validates metadata and uploaded parts before writing files to disk.
     */
    public String validateInput(Textbook tb, Part documentPart, Part coverPart, boolean requireDocument)
            throws SQLException {
        if (isBlank(tb.getTitle())) {
            return "Tên giáo trình không được để trống.";
        }
        if (tb.getTitle().trim().length() > 255) {
            return "Tên giáo trình không được vượt quá 255 ký tự.";
        }
        if (isBlank(tb.getAuthor())) {
            return "Tác giả không được để trống.";
        }
        if (tb.getAuthor().trim().length() > 150) {
            return "Tên tác giả không được vượt quá 150 ký tự.";
        }
        if (tb.getPublisher() != null && tb.getPublisher().trim().length() > 150) {
            return "Nhà xuất bản không được vượt quá 150 ký tự.";
        }
        if (tb.getIsbn() != null && tb.getIsbn().trim().length() > 30) {
            return "Mã ISBN không được vượt quá 30 ký tự.";
        }
        if (tb.getPublishYear() != null) {
            int maxYear = Year.now().getValue() + 1;
            if (tb.getPublishYear() < 1900 || tb.getPublishYear() > maxYear) {
                return "Năm xuất bản phải nằm trong khoảng 1900 đến " + maxYear + ".";
            }
        }
        if (tb.getCategoryId() <= 0 || categoryDAO.findById(tb.getCategoryId()) == null) {
            return "Vui lòng chọn danh mục môn học hợp lệ.";
        }

        boolean hasDoc = hasUploadedFile(documentPart);
        if (requireDocument && !hasDoc) {
            return "Vui lòng chọn file giáo trình điện tử (.pdf, .docx hoặc .pptx).";
        }
        if (hasDoc) {
            String docError = validateFilePart(documentPart, ALLOWED_DOC_EXTS, MAX_DOCUMENT_SIZE,
                    "File giáo trình chỉ hỗ trợ định dạng .pdf, .docx, .pptx (tối đa 25 MB).");
            if (docError != null) {
                return docError;
            }
        }

        if (hasUploadedFile(coverPart)) {
            String coverError = validateFilePart(coverPart, ALLOWED_COVER_EXTS, MAX_COVER_SIZE,
                    "Ảnh bìa chỉ hỗ trợ định dạng .jpg, .jpeg, .png, .webp (tối đa 5 MB).");
            if (coverError != null) {
                return coverError;
            }
        }

        return null;
    }

    /**
     * Persists a newly uploaded textbook and assigns status based on the creator's role.
     */
    public String create(Textbook tb, User currentUser, Part documentPart, Part coverPart, Path uploadRoot)
            throws SQLException, IOException {
        String validationError = validateInput(tb, documentPart, coverPart, true);
        if (validationError != null) {
            return validationError;
        }

        normalizeFields(tb);
        String storedDocName = null;
        String storedCoverName = null;
        try {
            storedDocName = saveUploadedFile(documentPart, uploadRoot, "");
            if (hasUploadedFile(coverPart)) {
                storedCoverName = saveUploadedFile(coverPart, uploadRoot, "covers/");
            }

            tb.setFileUrl(storedDocName);
            tb.setCoverImage(storedCoverName);
            tb.setCreatedBy(currentUser.getId());
            tb.setStatus(currentUser.isAdmin() ? STATUS_APPROVED : STATUS_PENDING);
            tb.setRejectReason(null);

            int newId = textbookDAO.insert(tb);
            if (newId <= 0) {
                deleteStoredFile(uploadRoot, storedDocName);
                deleteStoredFile(uploadRoot, storedCoverName);
                return "Không thể lưu giáo trình vào cơ sở dữ liệu.";
            }
            return null;
        } catch (SQLException | IOException e) {
            deleteStoredFile(uploadRoot, storedDocName);
            deleteStoredFile(uploadRoot, storedCoverName);
            throw e;
        }
    }

    /**
     * Updates an existing textbook. If a regular user resubmits a REJECTED textbook,
     * its status automatically returns to PENDING and the old rejection reason is cleared.
     */
    public String update(Textbook existing, Textbook formValues, User currentUser,
                         Part documentPart, Part coverPart, Path uploadRoot)
            throws SQLException, IOException {
        if (!canEdit(existing, currentUser)) {
            return "Bạn không có quyền chỉnh sửa giáo trình này.";
        }

        String validationError = validateInput(formValues, documentPart, coverPart, false);
        if (validationError != null) {
            return validationError;
        }

        normalizeFields(formValues);
        String oldDoc = existing.getFileUrl();
        String oldCover = existing.getCoverImage();
        String newDoc = null;
        String newCover = null;

        try {
            if (hasUploadedFile(documentPart)) {
                newDoc = saveUploadedFile(documentPart, uploadRoot, "");
                formValues.setFileUrl(newDoc);
            } else {
                formValues.setFileUrl(oldDoc);
            }

            if (hasUploadedFile(coverPart)) {
                newCover = saveUploadedFile(coverPart, uploadRoot, "covers/");
                formValues.setCoverImage(newCover);
            } else {
                formValues.setCoverImage(oldCover);
            }

            formValues.setId(existing.getId());
            if (currentUser.isAdmin()) {
                formValues.setStatus(existing.getStatus());
                formValues.setRejectReason(existing.getRejectReason());
            } else {
                // Resubmission from REJECTED always returns to PENDING for admin review
                formValues.setStatus(STATUS_PENDING);
                formValues.setRejectReason(null);
            }

            boolean updated = textbookDAO.update(formValues);
            if (!updated) {
                deleteStoredFile(uploadRoot, newDoc);
                deleteStoredFile(uploadRoot, newCover);
                return "Cập nhật giáo trình thất bại.";
            }

            if (newDoc != null) {
                deleteStoredFile(uploadRoot, oldDoc);
            }
            if (newCover != null) {
                deleteStoredFile(uploadRoot, oldCover);
            }
            return null;
        } catch (SQLException | IOException e) {
            deleteStoredFile(uploadRoot, newDoc);
            deleteStoredFile(uploadRoot, newCover);
            throw e;
        }
    }

    /**
     * Deletes a textbook record and cleans up its physical files.
     */
    public String delete(Textbook existing, User currentUser, Path uploadRoot) throws SQLException {
        if (!canDelete(existing, currentUser)) {
            return "Bạn không có quyền xóa giáo trình này.";
        }
        boolean deleted = textbookDAO.delete(existing.getId());
        if (!deleted) {
            return "Xóa giáo trình thất bại.";
        }
        deleteStoredFile(uploadRoot, existing.getFileUrl());
        deleteStoredFile(uploadRoot, existing.getCoverImage());
        return null;
    }

    /**
     * Approves a textbook and clears any prior rejection reason.
     */
    public String approve(int id) throws SQLException {
        Textbook existing = textbookDAO.findById(id);
        if (existing == null) {
            return "Không tìm thấy giáo trình cần duyệt.";
        }
        return textbookDAO.updateStatus(id, STATUS_APPROVED, null)
                ? null
                : "Duyệt giáo trình thất bại.";
    }

    /**
     * Rejects a textbook with a mandatory reason.
     */
    public String reject(int id, String reason) throws SQLException {
        Textbook existing = textbookDAO.findById(id);
        if (existing == null) {
            return "Không tìm thấy giáo trình cần từ chối.";
        }
        if (isBlank(reason)) {
            return "Vui lòng nhập lý do từ chối giáo trình.";
        }
        String trimmed = reason.trim();
        if (trimmed.length() > 500) {
            return "Lý do từ chối không được vượt quá 500 ký tự.";
        }
        return textbookDAO.updateStatus(id, STATUS_REJECTED, trimmed)
                ? null
                : "Từ chối giáo trình thất bại.";
    }

    /**
     * Resolves a stored relative path inside uploadRoot while preventing path traversal.
     */
    public Path resolveStoredFile(Path uploadRoot, String storedRelativeName) {
        if (uploadRoot == null || isBlank(storedRelativeName)) {
            return null;
        }
        Path rootNormalized = uploadRoot.toAbsolutePath().normalize();
        Path resolved = rootNormalized.resolve(storedRelativeName.trim()).normalize();
        if (!resolved.startsWith(rootNormalized)) {
            return null;
        }
        return resolved;
    }

    public static boolean isPdf(String fileUrl) {
        return fileUrl != null && fileUrl.toLowerCase(Locale.ROOT).endsWith(".pdf");
    }

    public static String getContentType(String fileName) {
        if (fileName == null) {
            return "application/octet-stream";
        }
        String lower = fileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".pdf")) {
            return "application/pdf";
        }
        if (lower.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }
        if (lower.endsWith(".pptx")) {
            return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        }
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return "application/octet-stream";
    }

    /**
     * Escapes HTML special characters to prevent XSS in JSP scriptlet output.
     */
    public static String esc(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&':
                    sb.append("&amp;");
                    break;
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                case '\'':
                    sb.append("&#39;");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    private String validateFilePart(Part part, Set<String> allowedExts, long maxBytes, String message) {
        String submitted = extractFileName(part);
        String ext = getExtension(submitted);
        if (!allowedExts.contains(ext) || part.getSize() <= 0 || part.getSize() > maxBytes) {
            return message;
        }
        return null;
    }

    private String saveUploadedFile(Part part, Path uploadRoot, String subDir) throws IOException {
        String ext = getExtension(extractFileName(part));
        String uniqueName = UUID.randomUUID().toString().replace("-", "") + ext;
        String relativePath = subDir + uniqueName;
        Path target = uploadRoot.toAbsolutePath().normalize().resolve(relativePath).normalize();
        Files.createDirectories(target.getParent());
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return relativePath;
    }

    private void deleteStoredFile(Path uploadRoot, String storedRelativeName) {
        Path resolved = resolveStoredFile(uploadRoot, storedRelativeName);
        if (resolved != null) {
            try {
                Files.deleteIfExists(resolved);
            } catch (IOException ignored) {
            }
        }
    }

    private boolean hasUploadedFile(Part part) {
        return part != null && part.getSize() > 0 && !isBlank(extractFileName(part));
    }

    private String extractFileName(Part part) {
        String submitted = part.getSubmittedFileName();
        if (submitted == null) {
            return "";
        }
        return Paths.get(submitted).getFileName().toString();
    }

    private String getExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot).toLowerCase(Locale.ROOT);
    }

    private void normalizeFields(Textbook tb) {
        tb.setTitle(tb.getTitle().trim());
        tb.setAuthor(tb.getAuthor().trim());
        tb.setPublisher(trimToNull(tb.getPublisher()));
        tb.setIsbn(trimToNull(tb.getIsbn()));
        tb.setDescription(trimToNull(tb.getDescription()));
    }

    private String normalizeStatusFilter(String status) {
        if (isBlank(status)) {
            return null;
        }
        String upper = status.trim().toUpperCase(Locale.ROOT);
        if (STATUS_PENDING.equals(upper) || STATUS_APPROVED.equals(upper) || STATUS_REJECTED.equals(upper)) {
            return upper;
        }
        return null;
    }

    private String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String trimmed = s.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
