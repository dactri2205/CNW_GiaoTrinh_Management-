<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    request.setAttribute("pageTitle", "Đăng ký tài khoản");
    String error = (String) request.getAttribute("error");
    String username = (String) request.getAttribute("username");
    String fullName = (String) request.getAttribute("fullName");
    String email = (String) request.getAttribute("email");
    if (username == null) username = "";
    if (fullName == null) fullName = "";
    if (email == null) email = "";
%>
<jsp:include page="/views/common/header.jsp" />

<div class="row justify-content-center py-4">
    <div class="col-md-6">
        <div class="card shadow-sm border-0">
            <div class="card-body p-4">
                <h4 class="card-title text-center mb-4">
                    <i class="bi bi-person-plus me-2 text-primary"></i>Đăng ký tài khoản
                </h4>

                <% if (error != null) { %>
                    <div class="alert alert-danger" role="alert">
                        <i class="bi bi-exclamation-circle me-1"></i><%= error %>
                    </div>
                <% } %>

                <form action="<%= request.getContextPath() %>/register" method="post">
                    <div class="mb-3">
                        <label for="username" class="form-label">Tên đăng nhập <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="username" name="username"
                               value="<%= username %>" minlength="4" maxlength="50" required>
                        <div class="form-text">4-50 ký tự, chỉ gồm chữ cái, số và dấu gạch dưới (_).</div>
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
                    <div class="row">
                        <div class="col-md-6 mb-3">
                            <label for="password" class="form-label">Mật khẩu <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" id="password" name="password"
                                   minlength="6" required>
                        </div>
                        <div class="col-md-6 mb-3">
                            <label for="confirmPassword" class="form-label">Xác nhận mật khẩu <span class="text-danger">*</span></label>
                            <input type="password" class="form-control" id="confirmPassword" name="confirmPassword"
                                   minlength="6" required>
                        </div>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Đăng ký</button>
                </form>

                <hr class="my-4">
                <p class="text-center mb-0 small text-muted">
                    Đã có tài khoản?
                    <a href="<%= request.getContextPath() %>/login">Đăng nhập</a>
                </p>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
