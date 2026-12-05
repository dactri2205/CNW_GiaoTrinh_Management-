<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, model.bean.Bookmark, model.bean.Textbook" %>
<%
    request.setAttribute("pageTitle", "Tủ sách cá nhân");
    @SuppressWarnings("unchecked")
    List<Bookmark> bookmarks = (List<Bookmark>) request.getAttribute("bookmarks");
    String keyword = (String) request.getAttribute("keyword");
    if (keyword == null) keyword = "";
    String ctx = request.getContextPath();
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<jsp:include page="/views/common/header.jsp" />

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">
        <i class="bi bi-bookmark-star me-2 text-primary"></i>Tủ sách cá nhân
    </h3>
    <a href="<%= ctx %>/textbooks?action=list" class="btn btn-outline-primary">
        <i class="bi bi-search me-1"></i>Khám phá thêm giáo trình
    </a>
</div>

<div class="card shadow-sm border-0 mb-3">
    <div class="card-body">
        <form action="<%= ctx %>/bookmarks" method="get" class="row g-2 align-items-center">
            <div class="col-md-6">
                <input type="text" class="form-control" name="keyword"
                       placeholder="Tìm theo tên giáo trình, mã, tác giả hoặc ghi chú..." value="<%= keyword %>">
            </div>
            <div class="col-auto">
                <button type="submit" class="btn btn-outline-primary">
                    <i class="bi bi-search me-1"></i>Tìm kiếm
                </button>
                <% if (!keyword.isEmpty()) { %>
                    <a href="<%= ctx %>/bookmarks" class="btn btn-outline-secondary ms-1">Đặt lại</a>
                <% } %>
            </div>
        </form>
    </div>
</div>

<% if (bookmarks == null || bookmarks.isEmpty()) { %>
    <div class="card shadow-sm border-0">
        <div class="card-body text-center text-muted py-5">
            <i class="bi bi-bookmark display-4 d-block mb-3"></i>
            <p class="mb-0">Tủ sách cá nhân của bạn chưa có giáo trình nào.</p>
        </div>
    </div>
<% } else { %>
    <div class="row g-3">
        <% for (Bookmark b : bookmarks) {
            Textbook t = b.getTextbook();
            String note = (b.getPersonalNote() != null) ? b.getPersonalNote() : "";
        %>
            <div class="col-12">
                <div class="card shadow-sm border-0">
                    <div class="card-body">
                        <div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-2">
                            <div>
                                <span class="badge bg-secondary me-1"><%= t.getCode() %></span>
                                <span class="badge bg-info text-dark me-1"><%= t.getCategoryName() %></span>
                                <h5 class="d-inline-block mb-0 ms-1">
                                    <a href="<%= ctx %>/textbooks?action=detail&id=<%= t.getId() %>"
                                       class="text-decoration-none">
                                        <%= t.getTitle() %>
                                    </a>
                                </h5>
                                <div class="text-muted small mt-1">
                                    Tác giả: <strong><%= t.getAuthor() %></strong>
                                    <% if (t.getPublishYear() != null) { %>
                                        &bull; Năm XB: <%= t.getPublishYear() %>
                                    <% } %>
                                    &bull; Lưu lúc: <%= b.getSavedAt() != null ? sdf.format(b.getSavedAt()) : "" %>
                                </div>
                            </div>

                            <div class="d-flex gap-2">
                                <a href="<%= ctx %>/textbooks?action=download&id=<%= t.getId() %>&inline=true"
                                   class="btn btn-sm btn-outline-primary" target="_blank">
                                    <i class="bi bi-eye"></i> Đọc
                                </a>
                                <a href="<%= ctx %>/textbooks?action=download&id=<%= t.getId() %>&inline=false"
                                   class="btn btn-sm btn-outline-success">
                                    <i class="bi bi-download"></i> Tải về
                                </a>
                                <form action="<%= ctx %>/bookmarks" method="post" class="d-inline"
                                      onsubmit="return confirm('Xóa giáo trình này khỏi tủ sách cá nhân?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="<%= b.getId() %>">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">
                                        <i class="bi bi-trash"></i> Xóa
                                    </button>
                                </form>
                            </div>
                        </div>

                        <form action="<%= ctx %>/bookmarks" method="post" class="row g-2 align-items-center mt-2">
                            <input type="hidden" name="action" value="updateNote">
                            <input type="hidden" name="id" value="<%= b.getId() %>">
                            <div class="col-md-10">
                                <input type="text" class="form-control form-control-sm" name="personalNote"
                                       maxlength="500" placeholder="Thêm ghi chú học tập cá nhân..."
                                       value="<%= note %>">
                            </div>
                            <div class="col-md-2">
                                <button type="submit" class="btn btn-sm btn-outline-secondary w-100">
                                    <i class="bi bi-save me-1"></i>Lưu ghi chú
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        <% } %>
    </div>
<% } %>

<jsp:include page="/views/common/footer.jsp" />
