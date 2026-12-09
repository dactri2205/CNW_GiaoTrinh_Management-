<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%
    request.setAttribute("pageTitle", "403 - Không có quyền truy cập");
%>
<jsp:include page="/views/common/header.jsp" />

<div class="row justify-content-center py-5">
    <div class="col-md-6 text-center">
        <div class="card shadow-sm border-0 p-4">
            <div class="display-1 fw-bold text-danger">403</div>
            <h4 class="mb-3">Bạn không có quyền truy cập trang này</h4>
            <p class="text-muted mb-4">
                Tài khoản hiện tại không đủ quyền để thực hiện thao tác hoặc xem tài nguyên được yêu cầu.
            </p>
            <div>
                <a href="<%= request.getContextPath() %>/textbooks?action=list" class="btn btn-primary">
                    <i class="bi bi-house-door me-1"></i>Về trang chủ
                </a>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
