<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="model.bean.User" %>
<%
    User currentUser = (User) session.getAttribute("currentUser");
    String ctx = request.getContextPath();
%>
<nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
    <div class="container">
        <a class="navbar-brand fw-semibold" href="<%= ctx %>/textbooks?action=list">
            <i class="bi bi-book-half me-2"></i>Thư viện Giáo trình
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNavbar"
                aria-controls="mainNavbar" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="mainNavbar">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <li class="nav-item">
                    <a class="nav-link" href="<%= ctx %>/textbooks?action=list">
                        <i class="bi bi-collection me-1"></i>Giáo trình
                    </a>
                </li>

                <% if (currentUser != null) { %>
                    <li class="nav-item">
                        <a class="nav-link" href="<%= ctx %>/textbooks?action=create">
                            <i class="bi bi-cloud-upload me-1"></i>Đóng góp
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<%= ctx %>/textbooks?action=my">
                            <i class="bi bi-journal-text me-1"></i>Giáo trình của tôi
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="<%= ctx %>/bookmarks">
                            <i class="bi bi-bookmark-star me-1"></i>Tủ sách
                        </a>
                    </li>
                <% } %>

                <% if (currentUser != null && currentUser.isAdmin()) { %>
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle text-warning fw-semibold" href="#" role="button"
                           data-bs-toggle="dropdown" aria-expanded="false">
                            <i class="bi bi-shield-lock me-1"></i>Quản trị
                        </a>
                        <ul class="dropdown-menu">
                            <li>
                                <a class="dropdown-item" href="<%= ctx %>/textbooks?action=adminList">
                                    Duyệt &amp; Quản lý giáo trình
                                </a>
                            </li>
                            <li>
                                <a class="dropdown-item" href="<%= ctx %>/categories">
                                    Quản lý danh mục
                                </a>
                            </li>
                            <li>
                                <a class="dropdown-item" href="<%= ctx %>/users">
                                    Quản lý người dùng
                                </a>
                            </li>
                        </ul>
                    </li>
                <% } %>
            </ul>

            <ul class="navbar-nav ms-auto">
                <% if (currentUser == null) { %>
                    <li class="nav-item">
                        <a class="nav-link" href="<%= ctx %>/login">
                            <i class="bi bi-box-arrow-in-right me-1"></i>Đăng nhập
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="btn btn-outline-light btn-sm ms-lg-2 mt-1 mt-lg-0" href="<%= ctx %>/register">
                            Đăng ký
                        </a>
                    </li>
                <% } else { %>
                    <li class="nav-item dropdown">
                        <a class="nav-link dropdown-toggle" href="#" role="button"
                           data-bs-toggle="dropdown" aria-expanded="false">
                            <i class="bi bi-person-circle me-1"></i>
                            <%= currentUser.getFullName() %>
                            <span class="badge bg-light text-primary ms-1"><%= currentUser.getRole() %></span>
                        </a>
                        <ul class="dropdown-menu dropdown-menu-end">
                            <li>
                                <a class="dropdown-item" href="<%= ctx %>/profile">
                                    <i class="bi bi-person me-2"></i>Hồ sơ cá nhân
                                </a>
                            </li>
                            <li><hr class="dropdown-divider"></li>
                            <li>
                                <a class="dropdown-item text-danger" href="<%= ctx %>/logout">
                                    <i class="bi bi-box-arrow-right me-2"></i>Đăng xuất
                                </a>
                            </li>
                        </ul>
                    </li>
                <% } %>
            </ul>
        </div>
    </div>
</nav>
