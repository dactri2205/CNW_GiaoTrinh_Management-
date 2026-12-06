<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map, java.net.URLEncoder, java.nio.charset.StandardCharsets, java.text.SimpleDateFormat, model.bean.Category, model.bean.Textbook, model.bo.TextbookBO" %>
<%
    request.setAttribute("pageTitle", "Quản lý & Kiểm duyệt Giáo trình");
    @SuppressWarnings("unchecked")
    List<Textbook> textbooks = (List<Textbook>) request.getAttribute("textbooks");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    @SuppressWarnings("unchecked")
    List<Integer> publishYears = (List<Integer>) request.getAttribute("publishYears");
    @SuppressWarnings("unchecked")
    Map<String, Integer> statusCounts = (Map<String, Integer>) request.getAttribute("statusCounts");

    String keyword = (String) request.getAttribute("keyword");
    if (keyword == null) keyword = "";
    Integer selectedCategoryId = (Integer) request.getAttribute("selectedCategoryId");
    Integer selectedPublishYear = (Integer) request.getAttribute("selectedPublishYear");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    if (selectedStatus == null) selectedStatus = "";

    Integer currentPageObj = (Integer) request.getAttribute("currentPage");
    Integer totalPagesObj = (Integer) request.getAttribute("totalPages");
    int currentPage = currentPageObj != null ? currentPageObj : 1;
    int totalPages = totalPagesObj != null ? totalPagesObj : 1;

    int pendingCount = statusCounts != null && statusCounts.get("PENDING") != null ? statusCounts.get("PENDING") : 0;
    int approvedCount = statusCounts != null && statusCounts.get("APPROVED") != null ? statusCounts.get("APPROVED") : 0;
    int rejectedCount = statusCounts != null && statusCounts.get("REJECTED") != null ? statusCounts.get("REJECTED") : 0;
    int allCount = pendingCount + approvedCount + rejectedCount;

    String ctx = request.getContextPath();
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    StringBuilder queryBase = new StringBuilder(ctx + "/textbooks?action=adminList");
    if (!keyword.isEmpty()) {
        queryBase.append("&keyword=").append(URLEncoder.encode(keyword, StandardCharsets.UTF_8));
    }
    if (selectedCategoryId != null) {
        queryBase.append("&categoryId=").append(selectedCategoryId);
    }
    if (selectedPublishYear != null) {
        queryBase.append("&publishYear=").append(selectedPublishYear);
    }
    if (!selectedStatus.isEmpty()) {
        queryBase.append("&status=").append(selectedStatus);
    }
%>
<jsp:include page="/views/common/header.jsp" />

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">
        <i class="bi bi-shield-check me-2 text-primary"></i>Kiểm duyệt &amp; Quản lý giáo trình
    </h3>
    <a href="<%= ctx %>/textbooks?action=create" class="btn btn-primary">
        <i class="bi bi-plus-circle me-1"></i>Thêm giáo trình mới
    </a>
</div>

<ul class="nav nav-pills mb-3 gap-1">
    <li class="nav-item">
        <a class="nav-link <%= selectedStatus.isEmpty() ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=adminList">
            Tất cả <span class="badge bg-secondary ms-1"><%= allCount %></span>
        </a>
    </li>
    <li class="nav-item">
        <a class="nav-link <%= "PENDING".equals(selectedStatus) ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=adminList&status=PENDING">
            Chờ duyệt <span class="badge bg-warning text-dark ms-1"><%= pendingCount %></span>
        </a>
    </li>
    <li class="nav-item">
        <a class="nav-link <%= "APPROVED".equals(selectedStatus) ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=adminList&status=APPROVED">
            Đã duyệt <span class="badge bg-success ms-1"><%= approvedCount %></span>
        </a>
    </li>
    <li class="nav-item">
        <a class="nav-link <%= "REJECTED".equals(selectedStatus) ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=adminList&status=REJECTED">
            Bị từ chối <span class="badge bg-danger ms-1"><%= rejectedCount %></span>
        </a>
    </li>
</ul>

<div class="card shadow-sm border-0 mb-3">
    <div class="card-body">
        <form action="<%= ctx %>/textbooks" method="get" class="row g-2 align-items-end">
            <input type="hidden" name="action" value="adminList">
            <div class="col-md-4">
                <label for="keyword" class="form-label small text-muted mb-1">Từ khóa</label>
                <input type="text" class="form-control" id="keyword" name="keyword"
                       placeholder="Tên, mã GT, tác giả hoặc ISBN..."
                       value="<%= TextbookBO.esc(keyword) %>">
            </div>
            <div class="col-md-3">
                <label for="categoryId" class="form-label small text-muted mb-1">Danh mục</label>
                <select class="form-select" id="categoryId" name="categoryId">
                    <option value="">-- Tất cả --</option>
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
                <label for="publishYear" class="form-label small text-muted mb-1">Năm XB</label>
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
            <div class="col-md-2">
                <label for="status" class="form-label small text-muted mb-1">Trạng thái</label>
                <select class="form-select" id="status" name="status">
                    <option value="">-- Tất cả --</option>
                    <option value="PENDING" <%= "PENDING".equals(selectedStatus) ? "selected" : "" %>>Chờ duyệt</option>
                    <option value="APPROVED" <%= "APPROVED".equals(selectedStatus) ? "selected" : "" %>>Đã duyệt</option>
                    <option value="REJECTED" <%= "REJECTED".equals(selectedStatus) ? "selected" : "" %>>Bị từ chối</option>
                </select>
            </div>
            <div class="col-md-1 d-flex gap-1">
                <button type="submit" class="btn btn-primary w-100" title="Lọc">
                    <i class="bi bi-search"></i>
                </button>
            </div>
        </form>
    </div>
</div>

<div class="card shadow-sm border-0">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th style="width: 100px;">Mã GT</th>
                    <th>Giáo trình</th>
                    <th>Danh mục</th>
                    <th>Người đăng</th>
                    <th style="width: 120px;">Trạng thái</th>
                    <th class="text-end" style="width: 320px;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (textbooks == null || textbooks.isEmpty()) { %>
                    <tr>
                        <td colspan="6" class="text-center text-muted py-5">
                            Không có giáo trình nào phù hợp.
                        </td>
                    </tr>
                <% } else {
                    for (Textbook tb : textbooks) {
                        String st = tb.getStatus();
                        boolean isPending = TextbookBO.STATUS_PENDING.equals(st);
                        boolean isApproved = TextbookBO.STATUS_APPROVED.equals(st);
                        boolean isRejected = TextbookBO.STATUS_REJECTED.equals(st);
                %>
                    <tr>
                        <td><span class="badge bg-secondary"><%= TextbookBO.esc(tb.getCode()) %></span></td>
                        <td>
                            <a href="<%= ctx %>/textbooks?action=detail&id=<%= tb.getId() %>"
                               class="fw-semibold text-decoration-none">
                                <%= TextbookBO.esc(tb.getTitle()) %>
                            </a>
                            <div class="text-muted small">
                                Tác giả: <%= TextbookBO.esc(tb.getAuthor()) %>
                                <% if (tb.getPublishYear() != null) { %>
                                    &bull; <%= tb.getPublishYear() %>
                                <% } %>
                            </div>
                            <% if (isRejected && tb.getRejectReason() != null && !tb.getRejectReason().isEmpty()) { %>
                                <div class="text-danger small mt-1">
                                    <i class="bi bi-chat-left-text me-1"></i><%= TextbookBO.esc(tb.getRejectReason()) %>
                                </div>
                            <% } %>
                        </td>
                        <td><span class="badge bg-info text-dark"><%= TextbookBO.esc(tb.getCategoryName()) %></span></td>
                        <td class="small">
                            <div><%= TextbookBO.esc(tb.getCreatorName()) %></div>
                            <div class="text-muted"><%= tb.getCreatedAt() != null ? sdf.format(tb.getCreatedAt()) : "" %></div>
                        </td>
                        <td>
                            <% if (isApproved) { %>
                                <span class="badge bg-success">Đã duyệt</span>
                            <% } else if (isPending) { %>
                                <span class="badge bg-warning text-dark">Chờ duyệt</span>
                            <% } else { %>
                                <span class="badge bg-danger">Bị từ chối</span>
                            <% } %>
                        </td>
                        <td class="text-end text-nowrap">
                            <a href="<%= ctx %>/textbooks?action=detail&id=<%= tb.getId() %>"
                               class="btn btn-sm btn-outline-primary" title="Xem chi tiết">
                                <i class="bi bi-eye"></i>
                            </a>

                            <% if (!isApproved) { %>
                                <form action="<%= ctx %>/textbooks" method="post" class="d-inline">
                                    <input type="hidden" name="action" value="approve">
                                    <input type="hidden" name="id" value="<%= tb.getId() %>">
                                    <input type="hidden" name="redirect" value="adminList">
                                    <button type="submit" class="btn btn-sm btn-success" title="Duyệt">
                                        <i class="bi bi-check-lg"></i> Duyệt
                                    </button>
                                </form>
                            <% } %>

                            <% if (!isRejected) { %>
                                <button type="button" class="btn btn-sm btn-outline-danger"
                                        data-bs-toggle="modal" data-bs-target="#rejectModal"
                                        data-id="<%= tb.getId() %>"
                                        data-title="<%= TextbookBO.esc(tb.getCode() + " - " + tb.getTitle()) %>">
                                    <i class="bi bi-x-lg"></i> <%= isApproved ? "Gỡ duyệt" : "Từ chối" %>
                                </button>
                            <% } %>

                            <a href="<%= ctx %>/textbooks?action=edit&id=<%= tb.getId() %>"
                               class="btn btn-sm btn-outline-warning" title="Chỉnh sửa">
                                <i class="bi bi-pencil-square"></i>
                            </a>

                            <form action="<%= ctx %>/textbooks" method="post" class="d-inline"
                                  onsubmit="return confirm('Xóa vĩnh viễn giáo trình <%= TextbookBO.esc(tb.getCode()) %>?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= tb.getId() %>">
                                <input type="hidden" name="redirect" value="adminList">
                                <button type="submit" class="btn btn-sm btn-outline-danger" title="Xóa">
                                    <i class="bi bi-trash"></i>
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

<% if (totalPages > 1) { %>
    <nav aria-label="Phân trang quản trị giáo trình" class="mt-3">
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

<div class="modal fade" id="rejectModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <form action="<%= ctx %>/textbooks" method="post" class="modal-content">
            <input type="hidden" name="action" value="reject">
            <input type="hidden" name="id" id="rejectTextbookId" value="">
            <input type="hidden" name="redirect" value="adminList">
            <div class="modal-header">
                <h5 class="modal-title text-danger">Từ chối giáo trình</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <p class="small text-muted mb-2" id="rejectTextbookTitle"></p>
                <label for="adminRejectReason" class="form-label">
                    Lý do từ chối <span class="text-danger">*</span>
                </label>
                <textarea class="form-control" id="adminRejectReason" name="rejectReason" rows="3"
                          maxlength="500" required
                          placeholder="Nhập lý do cụ thể để người dùng sửa và nộp lại..."></textarea>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button>
                <button type="submit" class="btn btn-danger">Xác nhận từ chối</button>
            </div>
        </form>
    </div>
</div>

<script>
    const rejectModal = document.getElementById('rejectModal');
    if (rejectModal) {
        rejectModal.addEventListener('show.bs.modal', function (event) {
            const btn = event.relatedTarget;
            document.getElementById('rejectTextbookId').value = btn.getAttribute('data-id');
            document.getElementById('rejectTextbookTitle').textContent = btn.getAttribute('data-title');
            document.getElementById('adminRejectReason').value = '';
        });
    }
</script>

<jsp:include page="/views/common/footer.jsp" />
