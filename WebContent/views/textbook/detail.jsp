<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.text.SimpleDateFormat, model.bean.Textbook, model.bean.User, model.bo.TextbookBO" %>
<%
    Textbook tb = (Textbook) request.getAttribute("textbook");
    Boolean isBookmarkedObj = (Boolean) request.getAttribute("isBookmarked");
    boolean isBookmarked = isBookmarkedObj != null && isBookmarkedObj;

    request.setAttribute("pageTitle", tb != null ? TextbookBO.esc(tb.getTitle()) : "Chi tiết giáo trình");
    User currentUser = (User) session.getAttribute("currentUser");
    String ctx = request.getContextPath();
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    boolean isAdmin = currentUser != null && currentUser.isAdmin();
    boolean isOwner = currentUser != null && tb != null && tb.getCreatedBy() == currentUser.getId();
    boolean isApproved = tb != null && TextbookBO.STATUS_APPROVED.equals(tb.getStatus());
    boolean isPending = tb != null && TextbookBO.STATUS_PENDING.equals(tb.getStatus());
    boolean isRejected = tb != null && TextbookBO.STATUS_REJECTED.equals(tb.getStatus());
    boolean hasCover = tb != null && tb.getCoverImage() != null && !tb.getCoverImage().trim().isEmpty();
%>
<jsp:include page="/views/common/header.jsp" />

<nav aria-label="breadcrumb" class="mb-3">
    <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="<%= ctx %>/textbooks?action=list">Kho giáo trình</a></li>
        <li class="breadcrumb-item active" aria-current="page"><%= TextbookBO.esc(tb.getCode()) %></li>
    </ol>
</nav>

<% if (isPending) { %>
    <div class="alert alert-warning d-flex align-items-center">
        <i class="bi bi-hourglass-split me-2 fs-5"></i>
        <div>Giáo trình này đang ở trạng thái <strong>Chờ duyệt (PENDING)</strong>, chưa hiển thị công khai.</div>
    </div>
<% } else if (isRejected) { %>
    <div class="alert alert-danger">
        <div class="fw-semibold mb-1">
            <i class="bi bi-x-circle me-1"></i>Giáo trình đã bị từ chối (REJECTED)
        </div>
        <div class="small">
            <strong>Lý do:</strong>
            <%= (tb.getRejectReason() != null && !tb.getRejectReason().isEmpty())
                    ? TextbookBO.esc(tb.getRejectReason()) : "Không có ghi chú lý do." %>
        </div>
    </div>
<% } %>

<div class="card shadow-sm border-0">
    <div class="card-body p-4">
        <div class="row g-4">
            <div class="col-md-4 col-lg-3">
                <% if (hasCover) { %>
                    <img src="<%= ctx %>/textbooks?action=cover&id=<%= tb.getId() %>"
                         class="img-fluid rounded border w-100 object-fit-cover"
                         style="max-height: 320px;"
                         alt="<%= TextbookBO.esc(tb.getTitle()) %>">
                <% } else { %>
                    <div class="bg-primary bg-opacity-10 text-primary rounded border d-flex flex-column justify-content-center align-items-center p-4"
                         style="height: 280px;">
                        <i class="bi bi-journal-bookmark display-1"></i>
                        <span class="badge bg-primary mt-3 fs-6"><%= TextbookBO.esc(tb.getCode()) %></span>
                    </div>
                <% } %>
            </div>

            <div class="col-md-8 col-lg-9">
                <div class="d-flex flex-wrap align-items-center gap-2 mb-2">
                    <span class="badge bg-secondary"><%= TextbookBO.esc(tb.getCode()) %></span>
                    <span class="badge bg-info text-dark"><%= TextbookBO.esc(tb.getCategoryName()) %></span>
                    <% if (isApproved) { %>
                        <span class="badge bg-success">Đã duyệt</span>
                    <% } else if (isPending) { %>
                        <span class="badge bg-warning text-dark">Chờ duyệt</span>
                    <% } else { %>
                        <span class="badge bg-danger">Bị từ chối</span>
                    <% } %>
                </div>

                <h2 class="h3 fw-bold mb-3"><%= TextbookBO.esc(tb.getTitle()) %></h2>

                <div class="row g-2 text-muted small mb-4">
                    <div class="col-sm-6">
                        <strong>Tác giả:</strong> <%= TextbookBO.esc(tb.getAuthor()) %>
                    </div>
                    <div class="col-sm-6">
                        <strong>Nhà xuất bản:</strong>
                        <%= tb.getPublisher() != null ? TextbookBO.esc(tb.getPublisher()) : "Đang cập nhật" %>
                    </div>
                    <div class="col-sm-6">
                        <strong>Năm xuất bản:</strong>
                        <%= tb.getPublishYear() != null ? tb.getPublishYear() : "Đang cập nhật" %>
                    </div>
                    <div class="col-sm-6">
                        <strong>ISBN:</strong>
                        <%= tb.getIsbn() != null ? TextbookBO.esc(tb.getIsbn()) : "Không có" %>
                    </div>
                    <div class="col-sm-6">
                        <strong>Người đóng góp:</strong> <%= TextbookBO.esc(tb.getCreatorName()) %>
                    </div>
                    <div class="col-sm-6">
                        <strong>Cập nhật lần cuối:</strong>
                        <%= tb.getUpdatedAt() != null ? sdf.format(tb.getUpdatedAt()) : "" %>
                    </div>
                </div>

                <div class="mb-4">
                    <h6 class="fw-semibold">Mô tả tài liệu</h6>
                    <p class="text-secondary mb-0" style="white-space: pre-line;"><%= (tb.getDescription() != null && !tb.getDescription().isEmpty())
                            ? TextbookBO.esc(tb.getDescription())
                            : "Chưa có mô tả chi tiết cho giáo trình này." %></p>
                </div>

                <hr>

                <div class="d-flex flex-wrap gap-2 align-items-center">
                    <% if (currentUser == null) { %>
                        <a href="<%= ctx %>/login" class="btn btn-primary">
                            <i class="bi bi-box-arrow-in-right me-1"></i>Đăng nhập để tải giáo trình
                        </a>
                    <% } else { %>
                        <% if (isApproved || isAdmin) { %>
                            <% if (TextbookBO.isPdf(tb.getFileUrl())) { %>
                                <a href="<%= ctx %>/textbooks?action=download&id=<%= tb.getId() %>&inline=true"
                                   class="btn btn-primary" target="_blank">
                                    <i class="bi bi-eye me-1"></i>Xem trực tuyến (PDF)
                                </a>
                            <% } %>
                            <a href="<%= ctx %>/textbooks?action=download&id=<%= tb.getId() %>&inline=false"
                               class="btn btn-outline-primary">
                                <i class="bi bi-download me-1"></i>Tải xuống
                            </a>
                        <% } else { %>
                            <span class="text-muted small">
                                Tệp sẽ khả dụng sau khi giáo trình được duyệt.
                            </span>
                        <% } %>

                        <% if (isApproved) { %>
                            <% if (isBookmarked) { %>
                                <a href="<%= ctx %>/bookmarks" class="btn btn-success">
                                    <i class="bi bi-bookmark-check-fill me-1"></i>Đã lưu trong tủ sách
                                </a>
                            <% } else { %>
                                <button type="button" class="btn btn-outline-success"
                                        data-bs-toggle="modal" data-bs-target="#bookmarkModal">
                                    <i class="bi bi-bookmark-plus me-1"></i>Lưu vào tủ sách
                                </button>
                            <% } %>
                        <% } %>

                        <% if (isAdmin || (isOwner && isRejected)) { %>
                            <a href="<%= ctx %>/textbooks?action=edit&id=<%= tb.getId() %>"
                               class="btn btn-warning">
                                <i class="bi bi-pencil-square me-1"></i>
                                <%= isAdmin ? "Chỉnh sửa" : "Sửa & Nộp lại" %>
                            </a>
                        <% } %>

                        <% if (isAdmin || (isOwner && (isPending || isRejected))) { %>
                            <form action="<%= ctx %>/textbooks" method="post" class="d-inline"
                                  onsubmit="return confirm('Bạn có chắc muốn xóa giáo trình này?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="<%= tb.getId() %>">
                                <input type="hidden" name="redirect" value="<%= isAdmin ? "adminList" : "my" %>">
                                <button type="submit" class="btn btn-outline-danger">
                                    <i class="bi bi-trash me-1"></i><%= isOwner && isPending && !isAdmin ? "Hủy yêu cầu" : "Xóa" %>
                                </button>
                            </form>
                        <% } %>

                        <% if (isAdmin) { %>
                            <% if (!isApproved) { %>
                                <form action="<%= ctx %>/textbooks" method="post" class="d-inline">
                                    <input type="hidden" name="action" value="approve">
                                    <input type="hidden" name="id" value="<%= tb.getId() %>">
                                    <input type="hidden" name="redirect" value="detail">
                                    <button type="submit" class="btn btn-success">
                                        <i class="bi bi-check-lg me-1"></i>Duyệt bài
                                    </button>
                                </form>
                            <% } %>
                            <% if (!isRejected) { %>
                                <button type="button" class="btn btn-danger"
                                        data-bs-toggle="modal" data-bs-target="#rejectDetailModal">
                                    <i class="bi bi-x-lg me-1"></i><%= isApproved ? "Gỡ duyệt / Từ chối" : "Từ chối" %>
                                </button>
                            <% } %>
                        <% } %>
                    <% } %>
                </div>
            </div>
        </div>
    </div>
</div>

<% if (currentUser != null && isApproved && !isBookmarked) { %>
<div class="modal fade" id="bookmarkModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <form action="<%= ctx %>/bookmarks" method="post" class="modal-content">
            <input type="hidden" name="action" value="add">
            <input type="hidden" name="textbookId" value="<%= tb.getId() %>">
            <input type="hidden" name="redirect" value="detail">
            <div class="modal-header">
                <h5 class="modal-title">Lưu vào tủ sách cá nhân</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <p class="small text-muted mb-2">
                    Giáo trình: <strong><%= TextbookBO.esc(tb.getTitle()) %></strong>
                </p>
                <label for="personalNote" class="form-label">Ghi chú học tập (tùy chọn)</label>
                <textarea class="form-control" id="personalNote" name="personalNote" rows="3"
                          maxlength="500" placeholder="Ví dụ: Chương cần ôn thi giữa kỳ..."></textarea>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Đóng</button>
                <button type="submit" class="btn btn-success">
                    <i class="bi bi-bookmark-check me-1"></i>Lưu vào tủ sách
                </button>
            </div>
        </form>
    </div>
</div>
<% } %>

<% if (isAdmin && !isRejected) { %>
<div class="modal fade" id="rejectDetailModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog">
        <form action="<%= ctx %>/textbooks" method="post" class="modal-content">
            <input type="hidden" name="action" value="reject">
            <input type="hidden" name="id" value="<%= tb.getId() %>">
            <input type="hidden" name="redirect" value="detail">
            <div class="modal-header">
                <h5 class="modal-title text-danger">Từ chối giáo trình</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <label for="detailRejectReason" class="form-label">
                    Lý do từ chối <span class="text-danger">*</span>
                </label>
                <textarea class="form-control" id="detailRejectReason" name="rejectReason" rows="3"
                          maxlength="500" required
                          placeholder="Nhập lý do cụ thể để người đóng góp chỉnh sửa lại..."></textarea>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Hủy</button>
                <button type="submit" class="btn btn-danger">Xác nhận từ chối</button>
            </div>
        </form>
    </div>
</div>
<% } %>

<jsp:include page="/views/common/footer.jsp" />
