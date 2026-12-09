<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.bean.User" %>
<%
    String formMode = (String) request.getAttribute("formMode");
    boolean isEdit = "edit".equals(formMode);
    request.setAttribute("pageTitle", isEdit ? "Cập nhật người dùng" : "Thêm người dùng mới");

    User targetUser = (User) request.getAttribute("targetUser");
    String error = (String) request.getAttribute("error");

    int id = (targetUser != null) ? targetUser.getId() : 0;
    String username = (targetUser != null && targetUser.getUsername() != null) ? targetUser.getUsername() : "";
    String fullName = (targetUser != null && targetUser.getFullName() != null) ? targetUser.getFullName() : "";
    String email = (targetUser != null && targetUser.getEmail() != null) ? targetUser.getEmail() : "";
    String role = (targetUser != null && targetUser.getRole() != null) ? targetUser.getRole() : "USER";
    int status = (targetUser != null) ? targetUser.getStatus() : 1;
    String ctx = request.getContextPath();
%>
<jsp:include page="/views/common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-7">
        <div class="card shadow-sm border-0">
            <div class="card-header bg-white fw-semibold">
                <i class="bi <%= isEdit ? "bi-pencil-square text-warning" : "bi-person-plus text-primary" %> me-2"></i>
                <%= isEdit ? "Cập nhật thông tin người dùng" : "Thêm người dùng mới" %>
            </div>
            <div class="card-body p-4">
                <% if (error != null) { %>
                    <div class="alert alert-danger" role="alert">
                        <i class="bi bi-exclamation-circle me-1"></i><%= error %>
                    </div>
                <% } %>

                <form action="<%= ctx %>/users" method="post">
                    <input type="hidden" name="action" value="<%= isEdit ? "edit" : "create" %>">
                    <% if (isEdit) { %>
                        <input type="hidden" name="id" value="<%= id %>">
                        <input type="hidden" name="username" value="<%= username %>">
                    <% } %>

                    <div class="mb-3">
                        <label for="username" class="form-label">Tên đăng nhập <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="username" name="username"
                               value="<%= username %>" <%= isEdit ? "disabled" : "minlength=\"4\" maxlength=\"50\" required" %>>
                    </div>

                    <div class="mb-3">
                        <label for="fullName" class="form-label">Họ và tên <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="fullName" name="fullName"
                               value="<%= fullName %>" maxlength="100" required>
                    </div>

                    <div class="mb-3">
                        <label for="email" class="form-label">Email <span class="text-danger">*</span></label>
                        <input type="email" class="form-control" id="email" name="email"
                               value="<%= email %>" maxlength="100" required>
                    </div>

                    <div class="mb-3">
                        <label for="password" class="form-label">
                            <%= isEdit ? "Mật khẩu mới (để trống nếu không đổi)" : "Mật khẩu *" %>
                        </label>
                        <input type="password" class="form-control" id="password" name="password"
                               minlength="6" <%= isEdit ? "" : "required" %>>
                    </div>

                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="role" class="form-label">Vai trò</label>
                            <select class="form-select" id="role" name="role">
                                <option value="USER" <%= "USER".equalsIgnoreCase(role) ? "selected" : "" %>>USER</option>
                                <option value="ADMIN" <%= "ADMIN".equalsIgnoreCase(role) ? "selected" : "" %>>ADMIN</option>
                            </select>
                        </div>
                        <div class="col-md-6 mb-3">
                            <label for="status" class="form-label">Trạng thái</label>
                            <select class="form-select" id="status" name="status">
                                <option value="1" <%= status == 1 ? "selected" : "" %>>Hoạt động (Active)</option>
                                <option value="0" <%= status == 0 ? "selected" : "" %>>Bị khóa (Locked)</option>
                            </select>
                        </div>
                    </div>

                    <div class="d-flex justify-content-between">
                        <a href="<%= ctx %>/users" class="btn btn-outline-secondary">
                            <i class="bi bi-arrow-left me-1"></i>Quay lại
                        </a>
                        <button type="submit" class="btn <%= isEdit ? "btn-warning" : "btn-primary" %>">
                            <i class="bi bi-save me-1"></i><%= isEdit ? "Lưu cập nhật" : "Tạo người dùng" %>
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
