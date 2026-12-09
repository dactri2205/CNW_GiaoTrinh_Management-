<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.text.SimpleDateFormat, model.bean.Textbook, model.bo.TextbookBO" %>
<%
    request.setAttribute("pageTitle", "Giáo trình của tôi");
    @SuppressWarnings("unchecked")
    List<Textbook> textbooks = (List<Textbook>) request.getAttribute("textbooks");
    String selectedStatus = (String) request.getAttribute("selectedStatus");
    if (selectedStatus == null) selectedStatus = "";

    Integer currentPageObj = (Integer) request.getAttribute("currentPage");
    Integer totalPagesObj = (Integer) request.getAttribute("totalPages");
    Integer totalItemsObj = (Integer) request.getAttribute("totalItems");
    int currentPage = currentPageObj != null ? currentPageObj : 1;
    int totalPages = totalPagesObj != null ? totalPagesObj : 1;
    int totalItems = totalItemsObj != null ? totalItemsObj : 0;

    String ctx = request.getContextPath();
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    String pageBase = ctx + "/textbooks?action=my"
            + (!selectedStatus.isEmpty() ? "&status=" + selectedStatus : "");
%>
<jsp:include page="/views/common/header.jsp" />

<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <div>
        <h3 class="mb-0">
            <i class="bi bi-journal-text me-2 text-primary"></i>Giáo trình đã đóng góp
        </h3>
        <div class="text-muted small mt-1">Tổng cộng: <strong><%= totalItems %></strong> giáo trình</div>
    </div>
    <a href="<%= ctx %>/textbooks?action=create" class="btn btn-primary">
        <i class="bi bi-cloud-upload me-1"></i>Đóng góp giáo trình mới
    </a>
</div>

<ul class="nav nav-pills mb-3 gap-1">
    <li class="nav-item">
        <a class="nav-link <%= selectedStatus.isEmpty() ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=my">Tất cả</a>
    </li>
    <li class="nav-item">
        <a class="nav-link <%= "PENDING".equals(selectedStatus) ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=my&status=PENDING">Chờ duyệt</a>
    </li>
    <li class="nav-item">
        <a class="nav-link <%= "APPROVED".equals(selectedStatus) ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=my&status=APPROVED">Đã duyệt</a>
    </li>
    <li class="nav-item">
        <a class="nav-link <%= "REJECTED".equals(selectedStatus) ? "active" : "" %>"
           href="<%= ctx %>/textbooks?action=my&status=REJECTED">Bị từ chối</a>
    </li>
</ul>

<div class="card shadow-sm border-0">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
                <tr>
                    <th style="width: 110px;">Mã GT</th>
                    <th>Tên giáo trình</th>
                    <th>Danh mục</th>
                    <th style="width: 150px;">Ngày gửi</th>
                    <th style="width: 130px;">Trạng thái</th>
                    <th class="text-end" style="width: 240px;">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <% if (textbooks == null || textbooks.isEmpty()) { %>
                    <tr>
                        <td colspan="6" class="text-center text-muted py-5">
                            Bạn chưa đóng góp giáo trình nào ở trạng thái này.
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
                            <div class="text-muted small">Tác giả: <%= TextbookBO.esc(tb.getAuthor()) %></div>
                            <% if (isRejected && tb.getRejectReason() != null && !tb.getRejectReason().isEmpty()) { %>
                                <div class="alert alert-danger py-1 px-2 mt-2 mb-0 small">
                                    <strong>Lý do từ chối:</strong> <%= TextbookBO.esc(tb.getRejectReason()) %>
                                </div>
                            <% } %>
                        </td>
                        <td><span class="badge bg-info text-dark"><%= TextbookBO.esc(tb.getCategoryName()) %></span></td>
                        <td class="text-muted small">
                            <%= tb.getCreatedAt() != null ? sdf.format(tb.getCreatedAt()) : "" %>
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
                               class="btn btn-sm btn-outline-primary">
                                <i class="bi bi-eye"></i> Chi tiết
                            </a>

                            <% if (isRejected) { %>
                                <a href="<%= ctx %>/textbooks?action=edit&id=<%= tb.getId() %>"
                                   class="btn btn-sm btn-outline-warning">
                                    <i class="bi bi-pencil-square"></i> Sửa &amp; Nộp lại
                                </a>
                            <% } %>

                            <% if (isPending || isRejected) { %>
                                <form action="<%= ctx %>/textbooks" method="post" class="d-inline"
                                      onsubmit="return confirm('Bạn có chắc muốn <%= isPending ? "hủy yêu cầu" : "xóa" %> giáo trình <%= TextbookBO.esc(tb.getCode()) %>?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="id" value="<%= tb.getId() %>">
                                    <input type="hidden" name="redirect" value="my">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">
                                        <i class="bi bi-trash"></i> <%= isPending ? "Hủy" : "Xóa" %>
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

<% if (totalPages > 1) { %>
    <nav aria-label="Phân trang giáo trình của tôi" class="mt-3">
        <ul class="pagination justify-content-center mb-0">
            <li class="page-item <%= currentPage <= 1 ? "disabled" : "" %>">
                <a class="page-link" href="<%= pageBase %>&page=<%= currentPage - 1 %>">&laquo;</a>
            </li>
            <% for (int p = 1; p <= totalPages; p++) { %>
                <li class="page-item <%= p == currentPage ? "active" : "" %>">
                    <a class="page-link" href="<%= pageBase %>&page=<%= p %>"><%= p %></a>
                </li>
            <% } %>
            <li class="page-item <%= currentPage >= totalPages ? "disabled" : "" %>">
                <a class="page-link" href="<%= pageBase %>&page=<%= currentPage + 1 %>">&raquo;</a>
            </li>
        </ul>
    </nav>
<% } %>

<jsp:include page="/views/common/footer.jsp" />
