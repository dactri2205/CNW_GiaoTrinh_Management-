<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.bean.User" %>
<%
    request.setAttribute("pageTitle", "Hồ sơ cá nhân");
    User currentUser = (User) session.getAttribute("currentUser");
    String profileError = (String) request.getAttribute("profileError");
    String passwordError = (String) request.getAttribute("passwordError");
    String ctx = request.getContextPath();
%>
<jsp:include page="/views/common/header.jsp" />

<div class="row g-4">
    <div class="col-md-6">
        <div class="card shadow-sm border-0 h-100">
            <div class="card-header bg-white fw-semibold">
                <i class="bi bi-person-lines-fill me-2 text-primary"></i>Thông tin cá nhân
            </div>
            <div class="card-body">
                <% if (profileError != null) { %>
                    <div class="alert alert-danger"><%= profileError %></div>
                <% } %>

                <form action="<%= ctx %>/profile" method="post">
                    <input type="hidden" name="action" value="updateProfile">
                    <div class="mb-3">
                        <label class="form-label">Tên đăng nhập</label>
                        <input type="text" class="form-control" value="<%= currentUser.getUsername() %>" disabled>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Vai trò</label>
                        <input type="text" class="form-control" value="<%= currentUser.getRole() %>" disabled>
                    </div>
                    <div class="mb-3">
                        <label for="fullName" class="form-label">Họ và tên</label>
                        <input type="text" class="form-control" id="fullName" name="fullName"
                               value="<%= currentUser.getFullName() %>" required>
                    </div>
                    <div class="mb-3">
                        <label for="email" class="form-label">Email</label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="<%= currentUser.getEmail() %>" required>
                    </div>
                    <button type="submit" class="btn btn-primary">
                        <i class="bi bi-save me-1"></i>Lưu thay đổi
                    </button>
                </form>
            </div>
        </div>
    </div>

    <div class="col-md-6">
        <div class="card shadow-sm border-0 h-100">
            <div class="card-header bg-white fw-semibold">
                <i class="bi bi-key me-2 text-warning"></i>Đổi mật khẩu
            </div>
            <div class="card-body">
                <% if (passwordError != null) { %>
                    <div class="alert alert-danger"><%= passwordError %></div>
                <% } %>

                <form action="<%= ctx %>/profile" method="post">
                    <input type="hidden" name="action" value="changePassword">
                    <div class="mb-3">
                        <label for="oldPassword" class="form-label">Mật khẩu hiện tại</label>
                        <input type="password" class="form-control" id="oldPassword" name="oldPassword" required>
                    </div>
                    <div class="mb-3">
                        <label for="newPassword" class="form-label">Mật khẩu mới</label>
                        <input type="password" class="form-control" id="newPassword" name="newPassword"
                               minlength="6" required>
                    </div>
                    <div class="mb-3">
                        <label for="confirmPassword" class="form-label">Xác nhận mật khẩu mới</label>
                        <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                               minlength="6" required>
                    </div>
                    <button type="submit" class="btn btn-warning">
                        <i class="bi bi-shield-check me-1"></i>Đổi mật khẩu
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
