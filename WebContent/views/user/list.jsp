<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.bean.User" %>
<%
    request.setAttribute("pageTitle", "Quản lý người dùng");
    @SuppressWarnings("unchecked")
    List<User> users = (List<User>) request.getAttribute("users");
    User currentUser = (User) session.getAttribute("currentUser");
    String keyword = (String) request.getAttribute("keyword");
    String roleFilter = (String) request.getAttribute("roleFilter");
    if (keyword == null) keyword = "";
    if (roleFilter == null) roleFilter = "";
    String ctx = request.getContextPath();
%>
<jsp:include page="/views/common/header.jsp" />

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">
        <i class="bi bi-people me-2 text-primary"></i>Quản lý người dùng
    </h3>
    <a href="<%= ctx %>/users?action=create" class="btn btn-primary">
        <i class="bi bi-person-plus me-1"></i>Thêm người dùng
    </a>
</div>

<div class="card shadow-sm border-0 mb-3">
    <div class="card-body">
        <form action="<%= ctx %>/users" method="get" class="row g-2 align-items-center">
            <div class="col-md-5">
                <input type="text" class="form-control" name="keyword"
                       placeholder="Tìm theo username, họ tên hoặc email..." value="<%= keyword %>">
            </div>
            <div class="col-md-3">
                <select class="form-select" name="role">
                    <option value="">-- Tất cả vai trò --</option>
                    <option value="USER" <%= "USER".equalsIgnoreCase(roleFilter) ? "selected" : "" %>>USER</option>
                    <option value="ADMIN" <%= "ADMIN".equalsIgnoreCase(roleFilter) ? "selected" : "" %>>ADMIN</option>
                </select>
            </div>
            <div class="col-auto">
                <button type="submit" class="btn btn-outline-primary">
                    <i class="bi bi-search me-1"></i>Tìm kiếm
                </button>
                <% if (!keyword.isEmpty() || !roleFilter.isEmpty()) { %>
                    <a href="<%= ctx %>/users" class="btn btn-outline-secondary ms-1">Đặt lại</a>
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
                    <th style="width: 60px;">ID</th>
                    <th>Tên đăng nhập</th>
                    <th>Họ và tên</th>
                    <th>Email</th>
                    <th style="width: 100px;">Vai trò</th>
                    <th style="width: 120px;">Trạng thái</th>
                    <th class="text-end" style="width: 240px;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (users == null || users.isEmpty()) { %>
                    <tr>
                        <td colspan="7" class="text-center text-muted py-4">
                            Không có người dùng nào phù hợp.
                        </td>
                    </tr>
                <% } else {
                    for (User u : users) {
                        boolean isSelf = (currentUser != null && currentUser.getId() == u.getId());
                        boolean isActive = (u.getStatus() == 1);
                %>
                    <tr>
                        <td><%= u.getId() %></td>
                        <td class="fw-semibold">
                            <%= u.getUsername() %>
                            <% if (isSelf) { %>
                                <span class="badge bg-info text-dark ms-1">Bạn</span>
                            <% } %>
                        </td>
                        <td><%= u.getFullName() %></td>
                        <td class="text-muted small"><%= u.getEmail() %></td>
                        <td>
                            <span class="badge <%= u.isAdmin() ? "bg-danger" : "bg-primary" %>">
                                <%= u.getRole() %>
                            </span>
                        </td>
                        <td>
                            <% if (isActive) { %>
                                <span class="badge bg-success">Hoạt động</span>
                            <% } else { %>
                                <span class="badge bg-secondary">Đã khóa</span>
                            <% } %>
                        </td>
                        <td class="text-end">
                            <a href="<%= ctx %>/users?action=edit&id=<%= u.getId() %>"
                               class="btn btn-sm btn-outline-warning">
                                <i class="bi bi-pencil-square"></i> Sửa
                            </a>

                            <% if (!isSelf) { %>
                                <form action="<%= ctx %>/users" method="post" class="d-inline"
                                      onsubmit="return confirm('Xác nhận <%= isActive ? "khóa" : "mở khóa" %> tài khoản <%= u.getUsername() %>?');">
                                    <input type="hidden" name="action" value="toggleStatus">
                                    <input type="hidden" name="id" value="<%= u.getId() %>">
                                    <button type="submit"
                                            class="btn btn-sm <%= isActive ? "btn-outline-secondary" : "btn-outline-success" %>">
                                        <i class="bi <%= isActive ? "bi-lock" : "bi-unlock" %>"></i>
                                        <%= isActive ? "Khóa" : "Mở" %>
                                    </button>
                                </form>

                                <form action="<%= ctx %>/users" method="post" class="d-inline"
                                      onsubmit="return confirm('Xóa cứng tài khoản <%= u.getUsername() %>? (Chỉ xóa được nếu chưa đóng góp giáo trình)');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="<%= u.getId() %>">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">
                                        <i class="bi bi-trash"></i>
                                    </button>
                                </form>
                            <% } %>
                        </td>
                    </tr>
                <%  }
                   } %>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/views/common/footer.jsp" />
