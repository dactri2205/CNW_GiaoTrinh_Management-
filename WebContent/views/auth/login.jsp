<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    request.setAttribute("pageTitle", "Đăng nhập");
    String error = (String) request.getAttribute("error");
    String identifier = (String) request.getAttribute("identifier");
    if (identifier == null) {
        identifier = "";
    }
%>
<jsp:include page="/views/common/header.jsp" />

<div class="row justify-content-center py-4">
    <div class="col-md-5">
        <div class="card shadow-sm border-0">
            <div class="card-body p-4">
                <h4 class="card-title text-center mb-4">
                    <i class="bi bi-box-arrow-in-right me-2 text-primary"></i>Đăng nhập
                </h4>

                <% if (error != null) { %>
                    <div class="alert alert-danger" role="alert">
                        <i class="bi bi-exclamation-circle me-1"></i><%= error %>
                    </div>
                <% } %>

                <form action="<%= request.getContextPath() %>/login" method="post">
                    <div class="mb-3">
                        <label for="identifier" class="form-label">Tên đăng nhập hoặc Email</label>
                        <input type="text" class="form-control" id="identifier" name="identifier"
                               value="<%= identifier %>" required autofocus>
                    </div>
                    <div class="mb-3">
                        <label for="password" class="form-label">Mật khẩu</label>
                        <input type="password" class="form-control" id="password" name="password" required>
                    </div>
                    <button type="submit" class="btn btn-primary w-100">Đăng nhập</button>
                </form>

                <hr class="my-4">
                <p class="text-center mb-0 small text-muted">
                    Chưa có tài khoản?
                    <a href="<%= request.getContextPath() %>/register">Đăng ký ngay</a>
                </p>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
