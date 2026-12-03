-- ============================================================================
-- CSDL: WEBSITE QUẢN LÝ GIÁO TRÌNH ĐIỆN TỬ (JSP - SERVLET MVC)
-- Hệ quản trị: MySQL 8.0 (utf8mb4)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS quan_ly_giao_trinh
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quan_ly_giao_trinh;

-- Xóa bảng cũ theo thứ tự ngược khóa ngoại (nếu chạy lại script)
DROP TABLE IF EXISTS bookmarks;
DROP TABLE IF EXISTS textbooks;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

-- ============================================================================
-- 1. Bảng users (Người dùng & Phân quyền)
-- ============================================================================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL COMMENT 'Mật khẩu băm SHA-256 (64 ký tự hex)',
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '1: Hoạt động, 0: Bị khóa',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. Bảng categories (Danh mục / Môn học)
-- ============================================================================
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    description TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. Bảng textbooks (Giáo trình điện tử & Trạng thái kiểm duyệt)
-- ============================================================================
CREATE TABLE textbooks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE COMMENT 'Mã giáo trình tự sinh (VD: GT-0001)',
    title VARCHAR(255) NOT NULL,
    author VARCHAR(150) NOT NULL,
    publisher VARCHAR(150) NULL,
    publish_year INT NULL,
    isbn VARCHAR(30) NULL,
    category_id INT NOT NULL,
    description TEXT NULL,
    file_url VARCHAR(500) NOT NULL COMMENT 'Tên/đường dẫn file trong WEB-INF/uploads/',
    cover_image VARCHAR(500) NULL COMMENT 'Ảnh bìa tùy chọn',
    status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    reject_reason VARCHAR(500) NULL COMMENT 'Lý do từ chối khi status = REJECTED',
    created_by INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_textbooks_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_textbooks_creator
        FOREIGN KEY (created_by) REFERENCES users(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,

    INDEX idx_textbooks_status (status),
    INDEX idx_textbooks_category (category_id),
    INDEX idx_textbooks_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 4. Bảng bookmarks (Tủ sách cá nhân của user)
-- ============================================================================
CREATE TABLE bookmarks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    textbook_id INT NOT NULL,
    personal_note VARCHAR(500) NULL,
    saved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uq_user_textbook (user_id, textbook_id),
    CONSTRAINT fk_bookmarks_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_bookmarks_textbook
        FOREIGN KEY (textbook_id) REFERENCES textbooks(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DỮ LIỆU MẪU (SEED DATA)
-- Mật khẩu mẫu dùng SHA2(..., 256) khớp với MessageDigest("SHA-256") của Java
-- ============================================================================

INSERT INTO users (username, password_hash, full_name, email, role, status) VALUES
('admin',       SHA2('admin123', 256), 'Quản trị viên Hệ thống', 'admin@giaotrinh.edu.vn',       'ADMIN', 1),
('sinhvien01',  SHA2('user123', 256),  'Nguyễn Văn An',          'an.nv@sv.giaotrinh.edu.vn',    'USER',  1),
('giangvien01', SHA2('user123', 256),  'TS. Trần Thị Bình',      'binh.tt@gv.giaotrinh.edu.vn',  'USER',  1);

INSERT INTO categories (code, name, description) VALUES
('DSTT',   'Đại số tuyến tính',               'Không gian vector, ma trận, định thức và ánh xạ tuyến tính'),
('KTLT',   'Kỹ thuật lập trình',              'Lập trình căn bản, hàm, mảng, con trỏ và xử lý tập tin'),
('THKTLT', 'TH kỹ thuật lập trình (1TC)',     'Bài tập thực hành môn Kỹ thuật lập trình'),
('THMLN',  'Triết học Mác - Lênin',           'Những nguyên lý cơ bản của chủ nghĩa Mác - Lênin'),
('NMN',    'Nhập môn ngành',                  'Tổng quan về ngành Công nghệ thông tin và định hướng nghề nghiệp'),
('AVA22',  'Anh văn A2.2',                    'Tiếng Anh trình độ A2.2'),
('CTMT',   'Cấu trúc máy tính và vi xử lý',   'Kiến trúc máy tính, tập lệnh hợp ngữ và hệ thống vi xử lý'),
('VL1',    'Vật lý 1',                        'Cơ học, nhiệt học và điện từ học đại cương'),
('CTDL',   'Cấu trúc dữ liệu',                'Danh sách liên kết, ngăn xếp, hàng đợi, cây và đồ thị'),
('TRR',    'Toán rời rạc',                    'Logic mệnh đề, quan hệ, lý thuyết đồ thị và tổ hợp'),
('PPT',    'Phương pháp tính',                'Giải gần đúng phương trình, nội suy, tích phân số và vi phân'),
('PBL1',   'PBL1: Dự án lập trình tính toán', 'Đồ án cơ sở lập trình giải quyết bài toán tính toán thực tế'),
('AVB11',  'Anh văn B1.1',                    'Tiếng Anh trình độ B1.1'),
('GT2',    'Giải tích 2',                     'Tích phân bội, tích phân đường, mặt và chuỗi số'),
('TNVL',   'TN Vật lý (Cơ-Nhiệt)',            'Tài liệu hướng dẫn thí nghiệm Vật lý phần Cơ - Nhiệt'),
('LTHDT',  'Lập trình hướng đối tượng',       'Đóng gói, kế thừa, đa hình, trừu tượng và lập trình Java/C++'),
('CSDL',   'Cơ sở dữ liệu',                   'Mô hình ER, đại số quan hệ, SQL và chuẩn hóa dữ liệu'),
('PTTKGT', 'Phân tích & thiết kế giải thuật', 'Độ phức tạp thuật toán, chia để trị, tham lam và quy hoạch động'),
('NLHDH',  'Nguyên lý hệ điều hành',          'Quản lý tiến trình, bộ nhớ, hệ thống tập tin và đồng bộ hóa');

INSERT INTO textbooks (code, title, author, publisher, publish_year, isbn, category_id, description, file_url, cover_image, status, reject_reason, created_by) VALUES
('GT-0001', 'Lập trình hướng đối tượng với Java', 'TS. Trần Thị Bình', 'NXB Đại học Quốc gia', 2025, '978-604-00-0001-1', 16,
 'Giáo trình hướng dẫn lập trình hướng đối tượng bằng ngôn ngữ Java, lớp, kế thừa, đa hình và giao diện.',
 'sample-oop-java.pdf', NULL, 'APPROVED', NULL, 1),

('GT-0002', 'Hệ quản trị Cơ sở dữ liệu MySQL', 'PGS.TS. Lê Minh Tâm', 'NXB Khoa học & Kỹ thuật', 2024, '978-604-00-0002-8', 17,
 'Thiết kế cơ sở dữ liệu quan hệ, chuẩn hóa, tối ưu truy vấn SQL và giao dịch trong MySQL 8.0.',
 'sample-mysql-8.pdf', NULL, 'APPROVED', NULL, 3),

('GT-0003', 'Giáo trình Toán rời rạc ứng dụng', 'ThS. Phạm Hoàng Nam', 'NXB Giáo dục', 2023, NULL, 10,
 'Tài liệu bài giảng và bài tập thực hành logic, tập hợp, quan hệ và lý thuyết đồ thị.',
 'sample-toan-roi-rac.pdf', NULL, 'APPROVED', NULL, 1),

('GT-0004', 'Slide bài giảng Cấu trúc dữ liệu', 'Nguyễn Văn An', NULL, 2026, NULL, 9,
 'Tổng hợp slide bài giảng danh sách liên kết, cây nhị phân tìm kiếm và đồ thị.',
 'sample-cau-truc-du-lieu.pdf', NULL, 'PENDING', NULL, 2),

('GT-0005', 'Tài liệu ôn tập Anh văn B1.1 (Bản nháp)', 'Nguyễn Văn An', NULL, 2025, NULL, 13,
 'Bộ đề luyện đọc hiểu và ngữ pháp tiếng Anh trình độ B1.1.',
 'sample-anh-van-b11.pdf', NULL, 'REJECTED', 'File PDF bị thiếu trang mục lục và lỗi font ở phần ngữ pháp, vui lòng kiểm tra và nộp lại.', 2);

INSERT INTO bookmarks (user_id, textbook_id, personal_note) VALUES
(2, 1, 'Đọc kỹ chương 3 về Tính kế thừa và Đa hình (Polymorphism) trong Java.'),
(2, 2, 'Xem lại phần JOIN và Index trước khi thi giữa kỳ.');
