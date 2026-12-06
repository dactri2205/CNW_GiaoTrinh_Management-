<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, model.bean.Category, model.bean.Textbook, model.bean.User, model.bo.TextbookBO" %>
<%
    String formMode = (String) request.getAttribute("formMode");
    boolean isEdit = "edit".equals(formMode);
    request.setAttribute("pageTitle", isEdit ? "Cập nhật giáo trình" : "Đóng góp giáo trình mới");

    Textbook tb = (Textbook) request.getAttribute("textbook");
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    String error = (String) request.getAttribute("error");
    User currentUser = (User) session.getAttribute("currentUser");
    String ctx = request.getContextPath();

    int id = tb != null ? tb.getId() : 0;
    String title = tb != null && tb.getTitle() != null ? tb.getTitle() : "";
    String author = tb != null && tb.getAuthor() != null ? tb.getAuthor() : "";
    String publisher = tb != null && tb.getPublisher() != null ? tb.getPublisher() : "";
    String publishYear = tb != null && tb.getPublishYear() != null ? String.valueOf(tb.getPublishYear()) : "";
    String isbn = tb != null && tb.getIsbn() != null ? tb.getIsbn() : "";
    int categoryId = tb != null ? tb.getCategoryId() : 0;
    String description = tb != null && tb.getDescription() != null ? tb.getDescription() : "";
    String existingFile = tb != null && tb.getFileUrl() != null ? tb.getFileUrl() : "";
    String rejectReason = tb != null && tb.getRejectReason() != null ? tb.getRejectReason() : "";
    boolean isRejected = tb != null && TextbookBO.STATUS_REJECTED.equals(tb.getStatus());
%>
<jsp:include page="/views/common/header.jsp" />

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card shadow-sm border-0">
            <div class="card-header bg-white fw-semibold py-3">
                <i class="bi <%= isEdit ? "bi-pencil-square text-warning" : "bi-cloud-upload text-primary" %> me-2"></i>
                <%= isEdit ? "Cập nhật giáo trình (" + TextbookBO.esc(tb.getCode()) + ")" : "Đóng góp giáo trình điện tử mới" %>
            </div>
            <div class="card-body p-4">
                <% if (error != null) { %>
                    <div class="alert alert-danger" role="alert">
                        <i class="bi bi-exclamation-circle me-1"></i><%= TextbookBO.esc(error) %>
                    </div>
                <% } %>

                <% if (isEdit && isRejected && !rejectReason.isEmpty()) { %>
                    <div class="alert alert-warning" role="alert">
                        <div class="fw-semibold"><i class="bi bi-info-circle me-1"></i>Lý do bị từ chối trước đó:</div>
                        <div class="small mt-1"><%= TextbookBO.esc(rejectReason) %></div>
                    </div>
                <% } %>

                <!-- action parameter is placed in URL query string so AuthorizationFilter reads it on multipart POST -->
                <form action="<%= ctx %>/textbooks?action=<%= isEdit ? "edit" : "create" %>"
                      method="post" enctype="multipart/form-data" id="textbookForm">
                    <% if (isEdit) { %>
                        <input type="hidden" name="id" value="<%= id %>">
                    <% } %>

                    <div class="row g-3">
                        <div class="col-12">
                            <label for="title" class="form-label">Tên giáo trình <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="title" name="title"
                                   value="<%= TextbookBO.esc(title) %>" maxlength="255" required>
                        </div>

                        <div class="col-md-6">
                            <label for="author" class="form-label">Tác giả <span class="text-danger">*</span></label>
                            <input type="text" class="form-control" id="author" name="author"
                                   value="<%= TextbookBO.esc(author) %>" maxlength="150" required>
                        </div>

                        <div class="col-md-6">
                            <label for="categoryId" class="form-label">Danh mục môn học <span class="text-danger">*</span></label>
                            <select class="form-select" id="categoryId" name="categoryId" required>
                                <option value="">-- Chọn môn học --</option>
                                <% if (categories != null) {
                                    for (Category c : categories) { %>
                                    <option value="<%= c.getId() %>" <%= c.getId() == categoryId ? "selected" : "" %>>
                                        <%= TextbookBO.esc(c.getCode()) %> - <%= TextbookBO.esc(c.getName()) %>
                                    </option>
                                <%  }
                                } %>
                            </select>
                        </div>

                        <div class="col-md-5">
                            <label for="publisher" class="form-label">Nhà xuất bản</label>
                            <input type="text" class="form-control" id="publisher" name="publisher"
                                   value="<%= TextbookBO.esc(publisher) %>" maxlength="150">
                        </div>

                        <div class="col-md-3">
                            <label for="publishYear" class="form-label">Năm xuất bản</label>
                            <input type="number" class="form-control" id="publishYear" name="publishYear"
                                   value="<%= TextbookBO.esc(publishYear) %>" min="1900" max="2030">
                        </div>

                        <div class="col-md-4">
                            <label for="isbn" class="form-label">Mã ISBN</label>
                            <input type="text" class="form-control" id="isbn" name="isbn"
                                   value="<%= TextbookBO.esc(isbn) %>" maxlength="30">
                        </div>

                        <div class="col-12">
                            <label for="description" class="form-label">Mô tả nội dung</label>
                            <textarea class="form-control" id="description" name="description" rows="4"><%= TextbookBO.esc(description) %></textarea>
                        </div>

                        <div class="col-md-6">
                            <label for="documentFile" class="form-label">
                                Tệp giáo trình (.pdf, .docx, .pptx)
                                <% if (!isEdit) { %><span class="text-danger">*</span><% } %>
                            </label>
                            <input type="file" class="form-control" id="documentFile" name="documentFile"
                                   accept=".pdf,.docx,.pptx" <%= isEdit ? "" : "required" %>>
                            <div class="form-text">
                                Khuyến nghị định dạng <strong>.pdf</strong> để xem trực tuyến (tối đa 25 MB).
                                <% if (isEdit && !existingFile.isEmpty()) { %>
                                    <br>File hiện tại: <code><%= TextbookBO.esc(existingFile) %></code> (để trống nếu giữ nguyên).
                                <% } %>
                            </div>
                        </div>

                        <div class="col-md-6">
                            <label for="coverFile" class="form-label">Ảnh bìa tùy chọn (.jpg, .png, .webp)</label>
                            <input type="file" class="form-control" id="coverFile" name="coverFile"
                                   accept=".jpg,.jpeg,.png,.webp">
                            <div class="form-text">Tối đa 5 MB. Nếu bỏ trống sẽ giữ ảnh hiện tại hoặc dùng ảnh mặc định.</div>
                        </div>
                    </div>

                    <div class="alert alert-light border mt-4 mb-3 small text-muted">
                        <i class="bi bi-shield-check me-1 text-primary"></i>
                        <% if (currentUser != null && currentUser.isAdmin()) { %>
                            Tài khoản <strong>ADMIN</strong>: giáo trình thêm mới sẽ được xuất bản (<code>APPROVED</code>) ngay lập tức.
                        <% } else if (isEdit) { %>
                            Sau khi lưu cập nhật, giáo trình sẽ chuyển về trạng thái <code>PENDING</code> để quản trị viên duyệt lại.
                        <% } else { %>
                            Mã giáo trình (<code>GT-xxxx</code>) được hệ thống tự động sinh. Giáo trình sẽ ở trạng thái <code>PENDING</code> chờ duyệt.
                        <% } %>
                    </div>

                    <div class="d-flex justify-content-between">
                        <a href="<%= ctx %>/textbooks?action=<%= (currentUser != null && currentUser.isAdmin()) ? "adminList" : "my" %>"
                           class="btn btn-outline-secondary">
                            <i class="bi bi-arrow-left me-1"></i>Quay lại
                        </a>
                        <button type="submit" class="btn <%= isEdit ? "btn-warning" : "btn-primary" %>">
                            <i class="bi bi-save me-1"></i>
                            <%= isEdit ? (currentUser != null && currentUser.isAdmin() ? "Lưu cập nhật" : "Lưu & Nộp duyệt lại") : "Tải lên giáo trình" %>
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    document.getElementById('textbookForm').addEventListener('submit', function (e) {
        const docInput = document.getElementById('documentFile');
        const coverInput = document.getElementById('coverFile');
        if (docInput.files.length > 0 && docInput.files[0].size > 25 * 1024 * 1024) {
            alert('Tệp giáo trình vượt quá kích thước tối đa 25 MB.');
            e.preventDefault();
            return;
        }
        if (coverInput.files.length > 0 && coverInput.files[0].size > 5 * 1024 * 1024) {
            alert('Ảnh bìa vượt quá kích thước tối đa 5 MB.');
            e.preventDefault();
        }
    });
</script>

<jsp:include page="/views/common/footer.jsp" />
