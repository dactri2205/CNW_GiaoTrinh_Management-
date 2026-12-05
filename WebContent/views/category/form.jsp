<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.bean.Category" %>
<%
    String formMode = (String) request.getAttribute("formMode");
    boolean isEdit = "edit".equals(formMode);
    request.setAttribute("pageTitle", isEdit ? "Cập nhật danh mục" : "Thêm danh mục mới");

    Category category = (Category) request.getAttribute("category");
    String error = (String) request.getAttribute("error");

    int id = (category != null) ? category.getId() : 0;
    String code = (category != null && category.getCode() != null) ? category.getCode() : "";
    String name = (category != null && category.getName() != null) ? category.getName() : "";
    String description = (category != null && category.getDescription() != null) ? category.getDescription() : "";
    String ctx = request.getContextPath();
%>
<jsp:include page="/views/common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-md-7">
        <div class="card shadow-sm border-0">
            <div class="card-header bg-white fw-semibold">
                <i class="bi <%= isEdit ? "bi-pencil-square text-warning" : "bi-plus-circle text-primary" %> me-2"></i>
                <%= isEdit ? "Cập nhật danh mục môn học" : "Thêm danh mục môn học mới" %>
            </div>
            <div class="card-body p-4">
                <% if (error != null) { %>
                    <div class="alert alert-danger" role="alert">
                        <i class="bi bi-exclamation-circle me-1"></i><%= error %>
                    </div>
                <% } %>

                <form action="<%= ctx %>/categories" method="post">
                    <input type="hidden" name="action" value="<%= isEdit ? "edit" : "create" %>">
                    <% if (isEdit) { %>
                        <input type="hidden" name="id" value="<%= id %>">
                    <% } %>

                    <div class="mb-3">
                        <label for="code" class="form-label">Mã môn học <span class="text-danger">*</span></label>
                        <input type="text" class="form-control text-uppercase" id="code" name="code"
                               value="<%= code %>" maxlength="20" required>
                        <div class="form-text">Tối đa 20 ký tự, chỉ gồm chữ cái, số, gạch ngang (-) hoặc gạch dưới (_).</div>
                    </div>

                    <div class="mb-3">
                        <label for="name" class="form-label">Tên môn học / Danh mục <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" id="name" name="name"
                               value="<%= name %>" maxlength="150" required>
                    </div>

                    <div class="mb-3">
                        <label for="description" class="form-label">Mô tả</label>
                        <textarea class="form-control" id="description" name="description" rows="3"><%= description %></textarea>
                    </div>

                    <div class="d-flex justify-content-between">
                        <a href="<%= ctx %>/categories" class="btn btn-outline-secondary">
                            <i class="bi bi-arrow-left me-1"></i>Quay lại
                        </a>
                        <button type="submit" class="btn <%= isEdit ? "btn-warning" : "btn-primary" %>">
                            <i class="bi bi-save me-1"></i><%= isEdit ? "Lưu cập nhật" : "Thêm danh mục" %>
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
