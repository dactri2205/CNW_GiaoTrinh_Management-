<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.net.URLEncoder, java.nio.charset.StandardCharsets, model.bean.Textbook, model.bean.Category, model.bean.User, model.bo.TextbookBO" %>
<%
    request.setAttribute("pageTitle", "Kho Giáo trình Điện tử");
    @SuppressWarnings("unchecked")
    List<Textbook> textbooks = (List<Textbook>) request.getAttribute("textbooks");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    @SuppressWarnings("unchecked")
    List<Integer> publishYears = (List<Integer>) request.getAttribute("publishYears");

    String keyword = (String) request.getAttribute("keyword");
    if (keyword == null) keyword = "";
    Integer selectedCategoryId = (Integer) request.getAttribute("selectedCategoryId");
    Integer selectedPublishYear = (Integer) request.getAttribute("selectedPublishYear");

    Integer currentPageObj = (Integer) request.getAttribute("currentPage");
    Integer totalPagesObj = (Integer) request.getAttribute("totalPages");
    Integer totalItemsObj = (Integer) request.getAttribute("totalItems");
    int currentPage = currentPageObj != null ? currentPageObj : 1;
    int totalPages = totalPagesObj != null ? totalPagesObj : 1;
    int totalItems = totalItemsObj != null ? totalItemsObj : 0;

    User currentUser = (User) session.getAttribute("currentUser");
    String ctx = request.getContextPath();

    StringBuilder queryBase = new StringBuilder(ctx + "/textbooks?action=search");
    if (!keyword.isEmpty()) {
        queryBase.append("&keyword=").append(URLEncoder.encode(keyword, StandardCharsets.UTF_8));
    }
    if (selectedCategoryId != null) {
        queryBase.append("&categoryId=").append(selectedCategoryId);
    }
    if (selectedPublishYear != null) {
        queryBase.append("&publishYear=").append(selectedPublishYear);
    }
%>
<jsp:include page="/views/common/header.jsp" />

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <div>
        <h3 class="mb-0">
            <i class="bi bi-journal-richtext me-2 text-primary"></i>Kho Giáo trình Điện tử
        </h3>
        <div class="text-muted small mt-1">
            Tìm thấy <strong><%= totalItems %></strong> giáo trình đã kiểm duyệt
        </div>
    </div>
    <% if (currentUser != null) { %>
        <a href="<%= ctx %>/textbooks?action=create" class="btn btn-primary">
            <i class="bi bi-cloud-upload me-1"></i>Đóng góp giáo trình
        </a>
    <% } %>
</div>

<div class="card shadow-sm border-0 mb-4">
    <div class="card-body">
        <form action="<%= ctx %>/textbooks" method="get" class="row g-2 align-items-end">
            <input type="hidden" name="action" value="search">
            <div class="col-md-5">
                <label for="keyword" class="form-label small text-muted mb-1">Từ khóa</label>
                <input type="text" class="form-control" id="keyword" name="keyword"
                       placeholder="Tên giáo trình, mã GT, tác giả hoặc ISBN..."
                       value="<%= TextbookBO.esc(keyword) %>">
            </div>
            <div class="col-md-3">
                <label for="categoryId" class="form-label small text-muted mb-1">Môn học / Danh mục</label>
                <select class="form-select" id="categoryId" name="categoryId">
                    <option value="">-- Tất cả danh mục --</option>
                    <% if (categories != null) {
                        for (Category c : categories) {
                            boolean selected = selectedCategoryId != null && selectedCategoryId.equals(c.getId()); %>
                        <option value="<%= c.getId() %>" <%= selected ? "selected" : "" %>>
                            <%= TextbookBO.esc(c.getCode()) %> - <%= TextbookBO.esc(c.getName()) %>
                        </option>
                    <%  }
                    } %>
                </select>
            </div>
            <div class="col-md-2">
                <label for="publishYear" class="form-label small text-muted mb-1">Năm xuất bản</label>
                <select class="form-select" id="publishYear" name="publishYear">
                    <option value="">-- Tất cả --</option>
                    <% if (publishYears != null) {
                        for (Integer y : publishYears) {
                            boolean selected = selectedPublishYear != null && selectedPublishYear.equals(y); %>
                        <option value="<%= y %>" <%= selected ? "selected" : "" %>><%= y %></option>
                    <%  }
                    } %>
                </select>
            </div>
            <div class="col-md-2 d-flex gap-2">
                <button type="submit" class="btn btn-primary flex-grow-1">
                    <i class="bi bi-search me-1"></i>Tìm
                </button>
                <% if (!keyword.isEmpty() || selectedCategoryId != null || selectedPublishYear != null) { %>
                    <a href="<%= ctx %>/textbooks?action=list" class="btn btn-outline-secondary" title="Đặt lại">
                        <i class="bi bi-arrow-counterclockwise"></i>
                    </a>
                <% } %>
            </div>
        </form>
    </div>
</div>

<% if (textbooks == null || textbooks.isEmpty()) { %>
    <div class="card shadow-sm border-0">
        <div class="card-body text-center text-muted py-5">
            <i class="bi bi-journal-x display-4 d-block mb-3"></i>
            <p class="mb-2">Không tìm thấy giáo trình nào phù hợp với điều kiện tìm kiếm.</p>
            <a href="<%= ctx %>/textbooks?action=list" class="btn btn-outline-primary btn-sm">
                Xem toàn bộ giáo trình
            </a>
        </div>
    </div>
<% } else { %>
    <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
        <% for (Textbook tb : textbooks) {
            boolean hasCover = tb.getCoverImage() != null && !tb.getCoverImage().trim().isEmpty();
        %>
            <div class="col">
                <div class="card h-100 shadow-sm border-0">
                    <% if (hasCover) { %>
                        <img src="<%= ctx %>/textbooks?action=cover&id=<%= tb.getId() %>"
                             class="card-img-top object-fit-cover" style="height: 190px;"
                             alt="<%= TextbookBO.esc(tb.getTitle()) %>">
                    <% } else { %>
                        <div class="bg-primary bg-opacity-10 text-primary d-flex flex-column justify-content-center align-items-center"
                             style="height: 190px;">
                            <i class="bi bi-book display-3"></i>
                            <span class="badge bg-primary mt-2"><%= TextbookBO.esc(tb.getCode()) %></span>
                        </div>
                    <% } %>
                    <div class="card-body d-flex flex-column">
                        <div class="mb-2">
                            <span class="badge bg-secondary me-1"><%= TextbookBO.esc(tb.getCode()) %></span>
                            <span class="badge bg-info text-dark"><%= TextbookBO.esc(tb.getCategoryName()) %></span>
                        </div>
                        <h5 class="card-title fs-6 fw-semibold mb-2">
                            <a href="<%= ctx %>/textbooks?action=detail&id=<%= tb.getId() %>"
                               class="text-decoration-none text-dark stretched-link">
                                <%= TextbookBO.esc(tb.getTitle()) %>
                            </a>
                        </h5>
                        <p class="card-text text-muted small mb-1">
                            <i class="bi bi-person me-1"></i><%= TextbookBO.esc(tb.getAuthor()) %>
                        </p>
                        <% if (tb.getPublishYear() != null) { %>
                            <p class="card-text text-muted small mb-0">
                                <i class="bi bi-calendar3 me-1"></i>Năm XB: <%= tb.getPublishYear() %>
                            </p>
                        <% } %>
                    </div>
                    <div class="card-footer bg-white border-top-0 pt-0 pb-3 d-flex justify-content-between align-items-center">
                        <span class="small text-muted">
                            <i class="bi bi-file-earmark-text me-1"></i>
                            <%= TextbookBO.isPdf(tb.getFileUrl()) ? "PDF" : "Tài liệu số" %>
                        </span>
                        <span class="text-primary small fw-semibold">
                            Xem chi tiết <i class="bi bi-arrow-right"></i>
                        </span>
                    </div>
                </div>
            </div>
        <% } %>
    </div>

    <% if (totalPages > 1) { %>
        <nav aria-label="Phân trang giáo trình" class="mt-4">
            <ul class="pagination justify-content-center mb-0">
                <li class="page-item <%= currentPage <= 1 ? "disabled" : "" %>">
                    <a class="page-link" href="<%= queryBase %>&page=<%= currentPage - 1 %>">&laquo;</a>
                </li>
                <% for (int p = 1; p <= totalPages; p++) { %>
                    <li class="page-item <%= p == currentPage ? "active" : "" %>">
                        <a class="page-link" href="<%= queryBase %>&page=<%= p %>"><%= p %></a>
                    </li>
                <% } %>
                <li class="page-item <%= currentPage >= totalPages ? "disabled" : "" %>">
                    <a class="page-link" href="<%= queryBase %>&page=<%= currentPage + 1 %>">&raquo;</a>
                </li>
            </ul>
        </nav>
    <% } %>
<% } %>

<jsp:include page="/views/common/footer.jsp" />
