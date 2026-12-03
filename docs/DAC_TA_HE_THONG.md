# TÀI LIỆU ĐẶC TẢ HỆ THỐNG (SRS)
## ĐỀ TÀI: WEBSITE QUẢN LÝ GIÁO TRÌNH ĐIỆN TỬ (JSP - SERVLET THEO MÔ HÌNH MVC)

---

## 1. Giới thiệu chung

### 1.1. Mục đích tài liệu
Tài liệu này mô tả chi tiết các yêu cầu chức năng, phi chức năng, kiến trúc hệ thống (JSP-Servlet theo mô hình MVC), cơ chế phân quyền (`guest`, `user`, `admin`), quy trình kiểm duyệt tài liệu và thiết kế cơ sở dữ liệu cho **Website Quản lý Giáo trình Điện tử**. Đây là tài liệu cơ sở để nhóm phát triển lập trình, kiểm thử và bảo vệ đồ án.

### 1.2. Phạm vi hệ thống
Hệ thống là **Website Quản lý Giáo trình Điện tử** (mô hình Thư viện số có kiểm duyệt), hỗ trợ lưu trữ, phân loại, tra cứu, đóng góp và tải tài liệu/giáo trình số (PDF, slide, tài liệu tham khảo). Hệ thống cung cấp đầy đủ các trang nghiệp vụ cốt lõi:
- **Xem thông tin** (Danh sách, Chi tiết giáo trình, Tủ sách cá nhân & Tải/Đọc tài liệu)
- **Chèn thông tin** (Upload giáo trình mới, Thêm danh mục, Thêm người dùng, Lưu tủ sách)
- **Cập nhật thông tin** (Sửa giáo trình, Duyệt/Từ chối giáo trình, Sửa danh mục, Phân quyền, Cập nhật hồ sơ)
- **Xóa thông tin** (Xóa giáo trình, Xóa danh mục, Khóa/Xóa người dùng, Xóa khỏi tủ sách)
- **Tìm kiếm thông tin** (Tra cứu đa tiêu chí)
- **Xác thực & Phân quyền** theo 3 vai trò: `guest`, `user`, `admin`.

### 1.3. Công nghệ sử dụng
| Thành phần | Công nghệ đề xuất |
| :--- | :--- |
| **Ngôn ngữ & Nền tảng** | Java (JDK 11 / 17), Jakarta/Java EE (JSP, Servlet, JSTL) |
| **Kiến trúc** | MVC (Model - View - Controller) kết hợp Servlet Filter |
| **Web Server / Container** | Apache Tomcat 9.x hoặc 10.x |
| **Cơ sở dữ liệu** | MySQL 8.0 (hoặc SQL Server) kết nối qua JDBC |
| **Giao diện (Frontend)** | HTML5, CSS3, Bootstrap 5, JavaScript |

---

## 2. Phân quyền và Tác nhân hệ thống (Actors & RBAC)

Hệ thống chia làm **3 nhóm quyền** chính:

1. **`guest` (Khách vãng lai - Chưa đăng nhập):**
   - Được **Xem danh sách**, **Xem chi tiết** (metadata: tên, tác giả, môn học, năm XB, mô tả, ảnh bìa) và **Tìm kiếm** các giáo trình đã được duyệt (`APPROVED`).
   - **Không được tải file PDF / đọc toàn văn** (nút Tải tài liệu sẽ yêu cầu đăng nhập), không được upload giáo trình, không được lưu tủ sách.
2. **`user` (Người dùng đã đăng nhập - Sinh viên / Giảng viên):**
   - Kế thừa toàn bộ quyền của `guest`, cộng thêm quyền **Tải xuống / Đọc toàn văn file giáo trình điện tử** (`APPROVED`).
   - Được **Upload (Chèn)** giáo trình mới lên hệ thống (mặc định ở trạng thái `PENDING` chờ duyệt).
   - Quyền **Cập nhật / Xóa** đối với giáo trình do chính mình upload (`created_by == currentUser.id`) phụ thuộc vào trạng thái:
     - `PENDING` (Chờ duyệt): Được **Hủy (Xóa)** yêu cầu upload để chỉnh sửa và upload lại; **không** sửa trực tiếp khi đang chờ duyệt.
     - `REJECTED` (Bị từ chối): Được **Cập nhật (Sửa & Nộp lại)** $\rightarrow$ chuyển về `PENDING`, hoặc **Xóa**.
     - `APPROVED` (Đã duyệt): **Không** được sửa hay xóa (đã thuộc kho chính thức; chỉ `admin` mới có quyền sửa/xóa).
   - Được quản lý **Hồ sơ cá nhân** và **Tủ sách cá nhân (`bookmarks`)**: lưu giáo trình yêu thích, ghi chú học tập, xóa khỏi tủ sách.
3. **`admin` (Quản trị viên):**
   - Toàn quyền **Xem, Chèn, Cập nhật, Xóa, Tìm kiếm** trên **tất cả** giáo trình (kể cả của `user` khác), Danh mục môn học và Tài khoản người dùng.
   - Giáo trình do `admin` thêm mới có thể đặt mặc định là `APPROVED` ngay.
   - Có quyền **Kiểm duyệt (`APPROVED` / `REJECTED` kèm lý do)** các giáo trình do `user` upload.

### Ma trận phân quyền theo trang chức năng

| Nhóm trang / Chức năng | `guest` | `user` | `admin` | Ghi chú |
| :--- | :---: | :---: | :---: | :--- |
| **Đăng nhập / Đăng ký / Đăng xuất** | ✅ (Login/Register) | ✅ (Logout) | ✅ (Logout) | `guest` đăng ký tài khoản mặc định là `USER` |
| **Xem thông tin giáo trình (Danh sách & Chi tiết)** | ✅ (Chỉ `APPROVED`, không tải file) | ✅ (`APPROVED` + bài của mình, được tải file) | ✅ (Tất cả trạng thái) | `guest` bấm Tải file sẽ chuyển hướng về trang Đăng nhập |
| **Tìm kiếm thông tin giáo trình** | ✅ (Chỉ `APPROVED`) | ✅ (Chỉ `APPROVED`) | ✅ (Tất cả + lọc theo trạng thái duyệt) | Tìm theo tên, mã, tác giả, ISBN, danh mục, năm XB |
| **Chèn thông tin (Upload / Thêm mới)** | ❌ | ✅ (Upload giáo trình $\rightarrow$ `PENDING`, Lưu bookmark) | ✅ (Thêm giáo trình $\rightarrow$ `APPROVED`, Thêm Danh mục, User) | `user` upload cần qua bước `admin` duyệt |
| **Cập nhật thông tin (Chỉnh sửa)** | ❌ | ⚠️ (Giáo trình `REJECTED` của mình, hồ sơ & bookmark) | ✅ (Toàn bộ + Duyệt/Từ chối bài) | `user` chỉ sửa được giáo trình của mình khi ở trạng thái `REJECTED` |
| **Xóa thông tin** | ❌ | ⚠️ (Giáo trình `PENDING`/`REJECTED` của mình & bookmark) | ✅ (Toàn bộ Giáo trình, Danh mục, User) | `user` hủy bài `PENDING` để upload lại; không xóa được bài `APPROVED` |
| **Quản lý người dùng & Phân quyền** | ❌ | ❌ | ✅ | Xem danh sách, tìm kiếm, thêm, sửa quyền, khóa/xóa User |

---

## 3. Quy trình kiểm duyệt giáo trình (Moderation Workflow)

```mermaid
stateDiagram-v2
    [*] --> PENDING : "User upload giáo trình mới"
    [*] --> APPROVED : "Admin tạo giáo trình trực tiếp"
    PENDING --> [*] : "User hủy yêu cầu (Xóa)"
    PENDING --> APPROVED : "Admin Duyệt (Approve)"
    PENDING --> REJECTED : "Admin Từ chối (Reject + Lý do)"
    REJECTED --> PENDING : "User sửa & Nộp lại"
    REJECTED --> [*] : "User xóa"
```

- **`PENDING` (Chờ duyệt):** Chỉ người upload (`created_by`) và `admin` nhìn thấy. Không hiển thị ở trang công khai của `guest`. Trong lúc chờ duyệt, `user` không sửa trực tiếp mà có thể chọn **Hủy (Xóa)** để sửa rồi upload lại.
- **`APPROVED` (Đã duyệt):** Hiển thị công khai cho `guest`, `user`, `admin` xem và tìm kiếm; `user` và `admin` được tải file. `user` **không** được phép sửa hoặc xóa giáo trình đã duyệt.
- **`REJECTED` (Bị từ chối):** Hiển thị cho người upload kèm `reject_reason` để biết lý do; `user` được **Sửa & Nộp lại** (trạng thái chuyển về `PENDING`) hoặc **Xóa**.

---

## 4. Đặc tả các trang chức năng chi tiết

### 4.1. Nhóm chức năng Xác thực (Authentication)
- **Trang Đăng nhập (`login.jsp` $\rightarrow$ `AuthServlet`):**
  - Nhập `username` (hoặc `email`) và `password`.
  - Kiểm tra thông tin trong CSDL; nếu hợp lệ và `status == 1`, khởi tạo `HttpSession` lưu `currentUser` (`User`), điều hướng về trang chủ (hoặc trang đang xem dở).
  - Nếu tài khoản bị khóa (`status == 0`), hiển thị thông báo lỗi.
- **Trang Đăng ký (`register.jsp` $\rightarrow$ `AuthServlet`):**
  - Dành cho `guest` tạo tài khoản mới với vai trò mặc định là `USER`.
  - Kiểm tra trùng lặp `username`/`email`, xác nhận mật khẩu.
- **Đăng xuất (`AuthServlet?action=logout`):**
  - Hủy `HttpSession` (`session.invalidate()`) và chuyển hướng về trang chủ.

### 4.2. Trang Xem thông tin (`view`)
1. **Xem danh sách giáo trình công khai (`textbook-list.jsp`):**
   - Hiển thị các giáo trình ở trạng thái `APPROVED`: Ảnh bìa, Mã giáo trình, Tên giáo trình, Tác giả, Danh mục/Môn học, Năm xuất bản.
   - Hỗ trợ **phân trang (Pagination)** (ví dụ: 10 bản ghi/trang).
2. **Xem chi tiết giáo trình (`textbook-detail.jsp`):**
   - Hiển thị đầy đủ metadata: Ảnh bìa, Mã, Tên, Tác giả, Nhà xuất bản, Năm xuất bản, ISBN, Mô tả chi tiết, Người đóng góp, Ngày cập nhật.
   - **Phân quyền hiển thị hành động:**
     - `guest`: Nút **"Đăng nhập để tải giáo trình"** (chuyển đến `/login`).
     - `user`: Nút **"Xem trực tuyến (PDF)"**, **"Tải xuống"** (`TextbookServlet?action=download&inline=true|false`) và **"Lưu vào tủ sách"**. (Không có nút Sửa/Xóa trên giáo trình `APPROVED`).
     - `admin`: Thấy toàn bộ nút Tải file, Sửa, Xóa, và nút **Duyệt (`APPROVED`) / Từ chối hoặc Gỡ duyệt (`REJECTED`)** tùy trạng thái hiện tại.
3. **Xem giáo trình đã đóng góp (`my-textbooks.jsp` - `user`):**
   - Liệt kê các giáo trình do chính `user` đăng nhập upload, kèm trạng thái (`PENDING`, `APPROVED`, `REJECTED`) và lý do từ chối (nếu có).
   - Nút hành động theo trạng thái: `PENDING` $\rightarrow$ nút **Hủy yêu cầu**; `REJECTED` $\rightarrow$ nút **Sửa & Nộp lại**, **Xóa**; `APPROVED` $\rightarrow$ chỉ nút **Xem chi tiết**.
4. **Xem danh sách Kiểm duyệt, Danh mục & Người dùng (`admin`):**
   - `admin-textbooks.jsp`: Xem tất cả giáo trình theo mọi trạng thái (có tab lọc nhanh `Chờ duyệt`).
   - `category-list.jsp`, `user-list.jsp`: Quản lý danh mục môn học và tài khoản người dùng.

### 4.3. Trang Chèn thông tin (`insert`)
1. **Upload / Chèn Giáo trình điện tử mới (`textbook-form.jsp?action=create` - `user`, `admin`):**
   - Form nhập:
     - **Bắt buộc:** Tên giáo trình, Tác giả, Danh mục (dropdown), File giáo trình điện tử (`.pdf`, `.docx`, `.pptx`, khuyến nghị `.pdf` để xem trực tuyến).
     - **Tùy chọn:** Nhà xuất bản, Năm xuất bản, ISBN, Mô tả, Ảnh bìa (nếu không upload sẽ dùng ảnh bìa mặc định).
   - **Mã giáo trình (`code`):** Hệ thống **tự động sinh** (VD: `GT-0001` theo `id` hoặc chuỗi định dạng chuẩn) khi lưu, người dùng không cần tự nhập để tránh lỗi trùng lặp.
   - Validation phía client & server: Không để trống các trường bắt buộc, năm xuất bản (nếu nhập) phải hợp lệ, dung lượng & định dạng file hợp lệ.
   - Tự động gán `created_by = currentUser.id`. Nếu `role == ADMIN` $\rightarrow$ `status = 'APPROVED'`; nếu `role == USER` $\rightarrow$ `status = 'PENDING'`.
2. **Chèn Danh mục môn học (`category-form.jsp` - `admin`):**
   - Form nhập: Mã môn học, Tên môn học, Mô tả.
3. **Chèn Người dùng mới (`user-form.jsp` - `admin`):**
   - `admin` tạo nhanh tài khoản và chỉ định vai trò (`USER` hoặc `ADMIN`).
4. **Lưu vào Tủ sách cá nhân (`BookmarkServlet?action=add` - `user`):**
   - Lưu giáo trình `APPROVED` vào tủ sách cá nhân kèm ghi chú học tập.

### 4.4. Trang Cập nhật thông tin (`update`)
1. **Cập nhật Giáo trình (`textbook-form.jsp?action=edit&id=...` - `user` chủ sở hữu ở trạng thái `REJECTED`, `admin`):**
   - Kiểm tra quyền ở Servlet:
     - `admin`: được sửa mọi giáo trình ở mọi trạng thái.
     - `user`: chỉ được sửa khi `textbook.created_by == currentUser.id` **VÀ** `textbook.status == 'REJECTED'`. Nếu bài đang `PENDING` hoặc đã `APPROVED`, từ chối truy cập (`403 Forbidden`).
   - Tải dữ liệu hiện tại lên form (nếu không upload file mới thì giữ nguyên file cũ).
   - Khi `user` lưu cập nhật từ `REJECTED`, hệ thống tự động chuyển `status` về `PENDING` và xóa `reject_reason` cũ để `admin` duyệt lại.
2. **Kiểm duyệt Giáo trình (`TextbookServlet?action=approve|reject` - `admin`):**
   - `admin` chuyển trạng thái sang `APPROVED` (tự động xóa `reject_reason` cũ nếu có) hoặc `REJECTED` (bắt buộc nhập `reject_reason` khi từ chối, áp dụng cho cả bài đang `PENDING` hoặc gỡ bài đã `APPROVED`).
3. **Cập nhật Danh mục / Người dùng (`admin`):**
   - Sửa thông tin danh mục; sửa thông tin người dùng, thay đổi `role` (`USER` $\leftrightarrow$ `ADMIN`) hoặc trạng thái (`Active`/`Locked`).
4. **Cập nhật Hồ sơ & Ghi chú Tủ sách cá nhân (`profile.jsp`, `bookmarks.jsp` - `user`, `admin`):**
   - Người dùng tự cập nhật Họ tên, Email, Đổi mật khẩu (yêu cầu nhập đúng mật khẩu cũ) và chỉnh sửa ghi chú cá nhân trong Tủ sách.

### 4.5. Trang Xóa thông tin (`delete`)
1. **Xóa / Hủy Giáo trình (`TextbookServlet?action=delete&id=...` - `user` chủ sở hữu khi `PENDING`/`REJECTED`, `admin`):**
   - Kiểm tra quyền ở Servlet:
     - `admin`: được xóa mọi giáo trình ở mọi trạng thái.
     - `user`: chỉ được hủy/xóa khi `textbook.created_by == currentUser.id` **VÀ** `textbook.status IN ('PENDING', 'REJECTED')`. Không được xóa bài đã `APPROVED`.
   - Hiển thị hộp thoại xác nhận trước khi xóa (`Confirm Delete`).
   - Thực hiện **xóa cứng** (`DELETE FROM textbooks` — các bản ghi liên quan trong `bookmarks` tự động xóa nhờ `ON DELETE CASCADE`) đồng thời xóa file tài liệu và ảnh bìa vật lý trên ổ đĩa server.
2. **Xóa Danh mục (`admin`):**
   - Không cho phép xóa danh mục nếu vẫn còn giáo trình thuộc danh mục đó.
3. **Xóa / Khóa Người dùng (`admin`):**
   - Không cho phép `admin` tự xóa chính tài khoản đang đăng nhập.
   - Nếu `user` đã từng đóng góp giáo trình (có bản ghi trong `textbooks`), chỉ cho phép **Khóa tài khoản (`status = 0`)**, không xóa cứng để tránh lỗi ràng buộc khóa ngoại và giữ nguyên giáo trình đã duyệt trong kho chung (chỉ xóa cứng được tài khoản chưa có dữ liệu đóng góp).
4. **Xóa khỏi Tủ sách cá nhân (`BookmarkServlet?action=delete` - `user`):**
   - Chỉ xóa được bản ghi thuộc `currentUser.id`.

### 4.6. Trang Tìm kiếm thông tin (`search`)
- **Tìm kiếm Giáo trình (`TextbookServlet?action=search` - `guest`, `user`, `admin`):**
  - Tìm theo **từ khóa** (`keyword`): Khớp tương đối (`LIKE %keyword%`) trên Tên giáo trình, Mã giáo trình, Tác giả, ISBN.
  - **Bộ lọc kết hợp:** Danh mục (`category_id`), Năm xuất bản (`publish_year`). Riêng `admin` có thêm bộ lọc Trạng thái duyệt (`status`).
  - `guest` và `user` ở trang tìm kiếm công khai chỉ thấy kết quả `APPROVED`.
  - Giữ nguyên tham số tìm kiếm khi chuyển trang (Pagination).
- **Tìm kiếm Người dùng (`UserServlet?action=search` - `admin`):**
  - Tìm theo `username`, `full_name`, `email` và lọc theo `role`.

---

## 5. Kiến trúc hệ thống (MVC + Filter)

Hệ thống tuân thủ mô hình **MVC** trong Java Web (JSP - Servlet):

```mermaid
flowchart LR
    Client["Trình duyệt (Client)"] --> Filter["AuthorizationFilter<br/>(Kiểm tra Session, Role & Quyền sở hữu)"]
    Filter -- "Chưa đăng nhập" --> Login["login.jsp"]
    Filter -- "Không đủ quyền (403)" --> Error403["403.jsp"]
    Filter -- "Hợp lệ" --> Controller["Controller (Servlets)<br/>AuthServlet, TextbookServlet,<br/>BookmarkServlet, CategoryServlet, UserServlet"]
    Controller <--> Model["Model (POJO & DAO)<br/>TextbookDAO, UserDAO,<br/>CategoryDAO, BookmarkDAO"]
    Model <--> DB[("MySQL Database")]
    Controller --> View["View (JSP + JSTL)<br/>list, detail, form, my-textbooks"]
    View --> Client
```

### 5.1. Tổ chức gói (Package Structure - Eclipse Dynamic Web Project MVC)
```text
src/
├── controller/                    # Servlets điều hướng
│   ├── AuthServlet.java           # /login, /register, /logout
│   ├── TextbookServlet.java       # /textbooks (list, detail, create, edit, delete, search, download, approve, reject)
│   ├── BookmarkServlet.java       # /bookmarks (tủ sách cá nhân của user)
│   ├── CategoryServlet.java       # /categories (admin)
│   └── UserServlet.java           # /users (admin), /profile (user)
├── filter/
│   ├── EncodingFilter.java        # Ép kiểu UTF-8 cho tiếng Việt
│   └── AuthorizationFilter.java   # Kiểm tra phân quyền guest / user / admin
└── model/
    ├── bean/                      # JavaBeans / POJO
    │   ├── User.java
    │   ├── Category.java
    │   ├── Textbook.java
    │   └── Bookmark.java
    ├── bo/                        # Business Object (Xử lý nghiệp vụ, gọi DAO)
    │   ├── UserBO.java
    │   ├── CategoryBO.java
    │   ├── TextbookBO.java
    │   └── BookmarkBO.java
    └── dao/                       # Data Access Object (Thao tác JDBC / MySQL)
        ├── DBConnection.java
        ├── UserDAO.java
        ├── CategoryDAO.java
        ├── TextbookDAO.java
        └── BookmarkDAO.java

WebContent/
├── views/
│   ├── common/                    # header.jsp, footer.jsp, navbar.jsp
│   ├── auth/                      # login.jsp, register.jsp, 403.jsp
│   ├── textbook/                  # list.jsp, detail.jsp, form.jsp, my-textbooks.jsp, admin-list.jsp
│   ├── bookmark/                  # list.jsp
│   ├── category/                  # list.jsp, form.jsp
│   └── user/                      # list.jsp, form.jsp, profile.jsp
├── WEB-INF/
│   ├── lib/                       # Thư viện .jar (mysql-connector-j, jstl)
│   └── uploads/                   # Lưu file giáo trình PDF/tài liệu (chặn truy cập URL trực tiếp)
└── assets/                        # css, js, images (ảnh bìa công khai)
```

### 5.2. Cơ chế kiểm soát phân quyền (`AuthorizationFilter` & Servlet)
1. **Tầng Filter (`AuthorizationFilter`):**
   - **Public URLs (`guest`, `user`, `admin`):** `/`, `/home`, `/login`, `/register`, `/textbooks` (với `action=list`, `action=detail`, `action=search`), `/assets/*`.
   - **User URLs (`user`, `admin`):** `/logout`, `/profile`, `/bookmarks/*`, `/textbooks?action=download|create|edit|delete|my`. Nếu chưa đăng nhập (`currentUser == null`) $\rightarrow$ chuyển hướng về `/login`.
   - **Admin URLs (`admin`):** `/textbooks?action=adminList|approve|reject`, `/categories/*`, `/users/*`. Nếu chưa đăng nhập $\rightarrow$ `/login`; nếu `role != "ADMIN"` $\rightarrow$ trả về HTTP `403 Forbidden` (`403.jsp`).
2. **Tầng Servlet (Chống lỗ hổng IDOR & Vượt trạng thái):**
   - Với `action=edit` trên `TextbookServlet`: truy vấn `textbook` từ DB trước; nếu `role != ADMIN`, bắt buộc kiểm tra `textbook.getCreatedBy() == user.getId() && "REJECTED".equals(textbook.getStatus())`, ngược lại trả về `403 Forbidden`.
   - Với `action=delete` trên `TextbookServlet`: nếu `role != ADMIN`, bắt buộc kiểm tra `textbook.getCreatedBy() == user.getId() && ("PENDING".equals(textbook.getStatus()) || "REJECTED".equals(textbook.getStatus()))`, ngược lại trả về `403 Forbidden`.
   - Với `action=detail` hoặc `action=download` khi giáo trình chưa duyệt (`status != 'APPROVED'`): chỉ cho phép `ADMIN` hoặc chính `created_by` xem, còn lại trả về `403` hoặc `404`.

---

## 6. Thiết kế Cơ sở dữ liệu (Database Design)

### 6.1. Sơ đồ thực thể kết hợp (ERD)

```mermaid
erDiagram
    USERS ||--o{ TEXTBOOKS : "uploads"
    CATEGORIES ||--o{ TEXTBOOKS : "contains"
    USERS ||--o{ BOOKMARKS : "saves"
    TEXTBOOKS ||--o{ BOOKMARKS : "bookmarked_in"

    USERS {
        int id PK
        varchar username UK
        varchar password_hash
        varchar full_name
        varchar email UK
        enum role "USER | ADMIN"
        tinyint status "1: Active, 0: Locked"
        timestamp created_at
    }

    CATEGORIES {
        int id PK
        varchar code UK
        varchar name
        text description
    }

    TEXTBOOKS {
        int id PK
        varchar code UK
        varchar title
        varchar author
        varchar publisher
        int publish_year
        varchar isbn
        int category_id FK
        text description
        varchar file_url
        varchar cover_image
        enum status "PENDING | APPROVED | REJECTED"
        varchar reject_reason
        int created_by FK
        timestamp created_at
        timestamp updated_at
    }

    BOOKMARKS {
        int id PK
        int user_id FK
        int textbook_id FK
        varchar personal_note
        timestamp saved_at
    }
```

### 6.2. Mô tả chi tiết các bảng

1. **Bảng `users`**
   - `id`: `INT AUTO_INCREMENT PRIMARY KEY`
   - `username`: `VARCHAR(50) NOT NULL UNIQUE`
   - `password_hash`: `VARCHAR(255) NOT NULL` (Lưu mật khẩu đã băm bằng **SHA-256** qua `MessageDigest` có sẵn trong JDK; seed sẵn 1 tài khoản `admin` mẫu trong file SQL khởi tạo)
   - `full_name`: `VARCHAR(100) NOT NULL`
   - `email`: `VARCHAR(100) NOT NULL UNIQUE`
   - `role`: `ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER'`
   - `status`: `TINYINT(1) NOT NULL DEFAULT 1` (`1`: Hoạt động, `0`: Bị khóa)
   - `created_at`: `TIMESTAMP DEFAULT CURRENT_TIMESTAMP`

2. **Bảng `categories` (Danh mục / Môn học)**
   - `id`: `INT AUTO_INCREMENT PRIMARY KEY`
   - `code`: `VARCHAR(20) NOT NULL UNIQUE` (VD: `CNTT`, `TOAN`)
   - `name`: `VARCHAR(150) NOT NULL`
   - `description`: `TEXT`

3. **Bảng `textbooks` (Giáo trình điện tử)**
   - `id`: `INT AUTO_INCREMENT PRIMARY KEY`
   - `code`: `VARCHAR(30) NOT NULL UNIQUE` (Mã giáo trình)
   - `title`: `VARCHAR(255) NOT NULL` (Tên giáo trình)
   - `author`: `VARCHAR(150) NOT NULL` (Tác giả)
   - `publisher`: `VARCHAR(150)` (Nhà xuất bản)
   - `publish_year`: `INT` (Năm xuất bản)
   - `isbn`: `VARCHAR(30)`
   - `category_id`: `INT NOT NULL` (Khóa ngoại tham chiếu `categories.id`)
   - `description`: `TEXT`
   - `file_url`: `VARCHAR(500) NOT NULL` (Đường dẫn file giáo trình PDF/tài liệu số)
   - `cover_image`: `VARCHAR(500)` (Đường dẫn ảnh bìa)
   - `status`: `ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING'`
   - `reject_reason`: `VARCHAR(500)` (Lý do từ chối khi `status = 'REJECTED'`)
   - `created_by`: `INT NOT NULL` (Khóa ngoại tham chiếu `users.id`, `ON DELETE RESTRICT` để bảo toàn giáo trình khi user bị khóa)
   - `created_at`: `TIMESTAMP DEFAULT CURRENT_TIMESTAMP`
   - `updated_at`: `TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`

4. **Bảng `bookmarks` (Tủ sách cá nhân - Dành cho `user`)**
   - `id`: `INT AUTO_INCREMENT PRIMARY KEY`
   - `user_id`: `INT NOT NULL` (FK $\rightarrow$ `users.id`, `ON DELETE CASCADE`)
   - `textbook_id`: `INT NOT NULL` (FK $\rightarrow$ `textbooks.id`, `ON DELETE CASCADE`)
   - `personal_note`: `VARCHAR(500)` (Ghi chú học tập cá nhân)
   - `saved_at`: `TIMESTAMP DEFAULT CURRENT_TIMESTAMP`
   - Ràng buộc `UNIQUE (user_id, textbook_id)` để mỗi user không lưu trùng 1 giáo trình.

---

## 7. Yêu cầu phi chức năng & Bảo mật

1. **Bảo mật (Security):**
   - **Chống SQL Injection:** Toàn bộ truy vấn JDBC trong tầng DAO bắt buộc sử dụng `PreparedStatement` với tham số `?`.
   - **Chống XSS:** Dữ liệu hiển thị trên JSP phải sử dụng `<c:out value="${...}" />`.
   - **Bảo mật mật khẩu:** Băm mật khẩu bằng **SHA-256** (sử dụng `java.security.MessageDigest` có sẵn trong JDK) trước khi lưu vào CSDL; seed sẵn 1 tài khoản `admin` mẫu khi khởi tạo database.
   - **Kiểm soát truy cập & Chống IDOR phía Server:** Kiểm tra `role` ở `AuthorizationFilter` và kiểm tra quyền sở hữu `created_by` ở `TextbookServlet` trước mọi thao tác `UPDATE` / `DELETE` / `DOWNLOAD`.
   - **Bảo mật Upload & Xem/Tải file:** File giáo trình lưu trong `WEB-INF/uploads/` để trình duyệt không truy cập URL trực tiếp được, bắt buộc đi qua `TextbookServlet?action=download` (hỗ trợ cả `inline=true` để xem PDF trực tuyến trên trình duyệt và `inline=false` để tải về). Đổi tên file bằng `UUID` khi lưu để tránh trùng lặp/ghi đè và kiểm tra định dạng file phía server.
2. **Hiệu năng & Trải nghiệm người dùng:**
   - Hỗ trợ đầy đủ bảng mã **UTF-8** trên Request, Response, JSP và Database (`utf8mb4`).
   - Có thông báo phản hồi (Flash message) rõ ràng sau mỗi thao tác.
   - Phân trang ở các trang danh sách và tìm kiếm.

---

## 8. Kế hoạch kiểm thử (Test Cases tóm tắt)

| STT | Kịch bản kiểm thử | Vai trò | Kết quả mong đợi |
| :--- | :--- | :---: | :--- |
| 1 | Xem danh sách, chi tiết và tìm kiếm giáo trình `APPROVED` | `guest` | Xem được metadata và tìm kiếm bình thường; không thấy bài `PENDING`/`REJECTED` |
| 2 | Bấm nút Tải file giáo trình hoặc truy cập `/textbooks?action=create` | `guest` | Bị chuyển hướng về trang `/login` |
| 3 | Upload giáo trình mới | `user` | Lưu vào CSDL với `status = PENDING`, chưa hiển thị cho `guest` |
| 4 | Hủy bài `PENDING` hoặc Sửa & Nộp lại bài `REJECTED` của chính mình | `user` | Hủy `PENDING` xóa được bài; sửa `REJECTED` thành công và chuyển về `PENDING` |
| 5 | Cố tình sửa/xóa bài `APPROVED` (của mình) hoặc sửa/xóa bài của người khác qua URL | `user` | Bị chặn với mã lỗi `403 Forbidden` (`403.jsp`) |
| 6 | Duyệt (`APPROVED`) hoặc Từ chối (`REJECTED` + lý do) bài của `user` | `admin` | Trạng thái cập nhật đúng; bài `APPROVED` hiển thị ngay cho `guest` |
| 7 | Quản lý Danh mục, Người dùng, Thêm/Sửa/Xóa bất kỳ giáo trình nào | `admin` | Thực hiện thành công toàn bộ CRUD; không tự xóa được chính tài khoản mình |
