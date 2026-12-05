package model.bo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.List;
import model.bean.User;
import model.dao.UserDAO;

/**
 * Business Object handling authentication, registration, and profile management.
 */
public class UserBO {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Hashes a raw string using SHA-256 (64 lowercase hex characters, matching MySQL SHA2).
     */
    public static String hashSha256(String raw) {
        if (raw == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Authenticates a user by username/email and raw password.
     * Throws IllegalArgumentException with a user-facing message on failure.
     */
    public User login(String identifier, String rawPassword) throws SQLException {
        if (isBlank(identifier) || isBlank(rawPassword)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }
        User user = userDAO.findByUsernameOrEmail(identifier.trim());
        if (user == null || !user.getPasswordHash().equalsIgnoreCase(hashSha256(rawPassword))) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác.");
        }
        if (user.getStatus() == 0) {
            throw new IllegalArgumentException("Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }
        return user;
    }

    /**
     * Registers a new USER account. Returns null on success or an error message on failure.
     */
    public String register(String username, String password, String confirmPassword,
                           String fullName, String email) throws SQLException {
        if (isBlank(username) || isBlank(password) || isBlank(fullName) || isBlank(email)) {
            return "Vui lòng điền đầy đủ tất cả các trường bắt buộc.";
        }
        username = username.trim();
        fullName = fullName.trim();
        email = email.trim();

        if (username.length() < 4 || username.length() > 50 || !username.matches("^[a-zA-Z0-9_]+$")) {
            return "Tên đăng nhập từ 4-50 ký tự, chỉ gồm chữ cái, số và dấu gạch dưới.";
        }
        if (password.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (!password.equals(confirmPassword)) {
            return "Mật khẩu xác nhận không khớp.";
        }
        if (userDAO.existsByUsername(username)) {
            return "Tên đăng nhập đã tồn tại.";
        }
        if (userDAO.existsByEmail(email, null)) {
            return "Email đã được sử dụng cho tài khoản khác.";
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPasswordHash(hashSha256(password));
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setRole("USER");
        newUser.setStatus(1);

        boolean inserted = userDAO.insert(newUser);
        return inserted ? null : "Đăng ký thất bại, vui lòng thử lại.";
    }

    /**
     * Updates the logged-in user's full name and email.
     */
    public String updateProfile(User currentUser, String fullName, String email) throws SQLException {
        if (isBlank(fullName) || isBlank(email)) {
            return "Họ tên và email không được để trống.";
        }
        fullName = fullName.trim();
        email = email.trim();

        if (userDAO.existsByEmail(email, currentUser.getId())) {
            return "Email đã được sử dụng bởi tài khoản khác.";
        }
        if (userDAO.updateProfile(currentUser.getId(), fullName, email)) {
            currentUser.setFullName(fullName);
            currentUser.setEmail(email);
            return null;
        }
        return "Cập nhật hồ sơ thất bại.";
    }

    /**
     * Changes the logged-in user's password after verifying the old password.
     */
    public String changePassword(User currentUser, String oldPassword,
                                 String newPassword, String confirmPassword) throws SQLException {
        if (isBlank(oldPassword) || isBlank(newPassword) || isBlank(confirmPassword)) {
            return "Vui lòng nhập đầy đủ mật khẩu cũ và mật khẩu mới.";
        }
        if (!currentUser.getPasswordHash().equalsIgnoreCase(hashSha256(oldPassword))) {
            return "Mật khẩu hiện tại không chính xác.";
        }
        if (newPassword.length() < 6) {
            return "Mật khẩu mới phải có ít nhất 6 ký tự.";
        }
        if (!newPassword.equals(confirmPassword)) {
            return "Mật khẩu xác nhận không khớp.";
        }

        String newHash = hashSha256(newPassword);
        if (userDAO.updatePassword(currentUser.getId(), newHash)) {
            currentUser.setPasswordHash(newHash);
            return null;
        }
        return "Đổi mật khẩu thất bại.";
    }

    public List<User> getAllUsers(String keyword, String roleFilter) throws SQLException {
        return userDAO.findAll(keyword, roleFilter);
    }

    public User getById(int id) throws SQLException {
        return userDAO.findById(id);
    }

    /**
     * Creates a user from the admin panel with a specified role and status.
     */
    public String createByAdmin(String username, String password, String fullName,
                                String email, String role, int status) throws SQLException {
        if (isBlank(username) || isBlank(password) || isBlank(fullName) || isBlank(email)) {
            return "Vui lòng điền đầy đủ tên đăng nhập, mật khẩu, họ tên và email.";
        }
        username = username.trim();
        fullName = fullName.trim();
        email = email.trim();
        String normalizedRole = normalizeRole(role);

        if (username.length() < 4 || username.length() > 50 || !username.matches("^[a-zA-Z0-9_]+$")) {
            return "Tên đăng nhập từ 4-50 ký tự, chỉ gồm chữ cái, số và dấu gạch dưới (_).";
        }
        if (password.length() < 6) {
            return "Mật khẩu phải có ít nhất 6 ký tự.";
        }
        if (userDAO.existsByUsername(username)) {
            return "Tên đăng nhập đã tồn tại.";
        }
        if (userDAO.existsByEmail(email, null)) {
            return "Email đã được sử dụng cho tài khoản khác.";
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPasswordHash(hashSha256(password));
        newUser.setFullName(fullName);
        newUser.setEmail(email);
        newUser.setRole(normalizedRole);
        newUser.setStatus(status == 0 ? 0 : 1);

        return userDAO.insert(newUser) ? null : "Thêm người dùng thất bại.";
    }

    /**
     * Updates a user's details, role, status, and optional new password from the admin panel.
     */
    public String updateByAdmin(User currentAdmin, int targetId, String fullName, String email,
                                String role, int status, String newPassword) throws SQLException {
        User existing = userDAO.findById(targetId);
        if (existing == null) {
            return "Không tìm thấy người dùng cần cập nhật.";
        }
        if (isBlank(fullName) || isBlank(email)) {
            return "Họ tên và email không được để trống.";
        }
        fullName = fullName.trim();
        email = email.trim();
        String normalizedRole = normalizeRole(role);
        int normalizedStatus = (status == 0) ? 0 : 1;

        if (currentAdmin.getId() == targetId) {
            if (!"ADMIN".equals(normalizedRole)) {
                return "Bạn không thể tự hạ quyền ADMIN của chính mình.";
            }
            if (normalizedStatus == 0) {
                return "Bạn không thể tự khóa tài khoản của chính mình.";
            }
        }
        if (userDAO.existsByEmail(email, targetId)) {
            return "Email đã được sử dụng bởi tài khoản khác.";
        }
        if (!isBlank(newPassword) && newPassword.length() < 6) {
            return "Mật khẩu mới phải có ít nhất 6 ký tự.";
        }

        boolean updated = userDAO.updateByAdmin(targetId, fullName, email, normalizedRole, normalizedStatus);
        if (!updated) {
            return "Cập nhật người dùng thất bại.";
        }
        if (!isBlank(newPassword)) {
            userDAO.updatePassword(targetId, hashSha256(newPassword));
        }
        if (currentAdmin.getId() == targetId) {
            currentAdmin.setFullName(fullName);
            currentAdmin.setEmail(email);
        }
        return null;
    }

    /**
     * Toggles a user's status between active (1) and locked (0).
     */
    public String toggleStatus(User currentAdmin, int targetId) throws SQLException {
        if (currentAdmin.getId() == targetId) {
            return "Bạn không thể tự khóa hoặc mở khóa tài khoản đang đăng nhập.";
        }
        User target = userDAO.findById(targetId);
        if (target == null) {
            return "Người dùng không tồn tại.";
        }
        int nextStatus = (target.getStatus() == 1) ? 0 : 1;
        return userDAO.updateStatus(targetId, nextStatus) ? null : "Thay đổi trạng thái tài khoản thất bại.";
    }

    /**
     * Hard-deletes a user only if they have not uploaded any textbooks.
     */
    public String deleteByAdmin(User currentAdmin, int targetId) throws SQLException {
        if (currentAdmin.getId() == targetId) {
            return "Bạn không thể tự xóa chính tài khoản đang đăng nhập.";
        }
        User target = userDAO.findById(targetId);
        if (target == null) {
            return "Người dùng không tồn tại.";
        }
        int uploadedCount = userDAO.countTextbooksByUser(targetId);
        if (uploadedCount > 0) {
            return "Không thể xóa cứng tài khoản \"" + target.getUsername()
                    + "\" vì đã đóng góp " + uploadedCount
                    + " giáo trình. Vui lòng dùng chức năng Khóa tài khoản.";
        }
        return userDAO.delete(targetId) ? null : "Xóa người dùng thất bại.";
    }

    private String normalizeRole(String role) {
        return "ADMIN".equalsIgnoreCase(role) ? "ADMIN" : "USER";
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
