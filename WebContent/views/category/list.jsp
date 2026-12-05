<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.bean.Category" %>
<%
    request.setAttribute("pageTitle", "Quản lý danh mục môn học");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    String keyword = (String) request.getAttribute("keyword");
    if (keyword == null) keyword = "";
    String ctx = request.getContextPath();
%>
<jsp:include page="/views/common/header.jsp" />

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">
        <i class="bi bi-folder2-open me-2 text-primary"></i>Quản lý danh mục môn học
    </h3>
    <a href="<%= ctx %>/categories?action=create" class="btn btn-primary">
        <i class="bi bi-plus-circle me-1"></i>Thêm danh mục
    </a>
</div>

<div class="card shadow-sm border-0 mb-3">
    <div class="card-body">
        <form action="<%= ctx %>/categories" method="get" class="row g-2 align-items-center">
            <div class="col-md-6">
                <input type="text" class="form-control" name="keyword"
                       placeholder="Tìm theo mã hoặc tên môn học..." value="<%= keyword %>">
            </div>
            <div class="col-auto">
                <button type="submit" class="btn btn-outline-primary">
                    <i class="bi bi-search me-1"></i>Tìm kiếm
                </button>
                <% if (!keyword.isEmpty()) { %>
                    <a href="<%= ctx %>/categories" class="btn btn-outline-secondary ms-1">Đặt lại</a>
                <% } %>
            </div>
        </form>
    </div>
</div>

<div class="card shadow-sm border-0">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th style="width: 70px;">ID</th>
                    <th style="width: 140px;">Mã môn</th>
                    <th>Tên môn học / Danh mục</th>
                    <th>Mô tả</th>
                    <th class="text-end" style="width: 170px;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (categories == null || categories.isEmpty()) { %>
                    <tr>
                        <td colspan="5" class="text-center text-muted py-4">
                            Không có danh mục nào phù hợp.
                        </td>
                    </tr>
                <% } else {
                    for (Category c : categories) { %>
                    <tr>
                        <td><%= c.getId() %></td>
                        <td><span class="badge bg-secondary"><%= c.getCode() %></span></td>
                        <td class="fw-semibold"><%= c.getName() %></td>
                        <td class="text-muted small"><%= c.getDescription() != null ? c.getDescription() : "" %></td>
                        <td class="text-end">
                            <a href="<%= ctx %>/categories?action=edit&id=<%= c.getId() %>"
                               class="btn btn-sm btn-outline-warning">
                                <i class="bi bi-pencil-square"></i> Sửa
                            </a>
                            <form action="<%= ctx %>/categories" method="post" class="d-inline"
                                  onsubmit="return confirm('Bạn có chắc muốn xóa danh mục <%= c.getName() %>?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= c.getId() %>">
                                <button type="submit" class="btn btn-sm btn-outline-danger">
                                    <i class="bi bi-trash"></i> Xóa
                                </button>
                            </form>
                        </td>
                    </tr>
                <%  }
                   } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
