-- 创建数据库
CREATE DATABASE IF NOT EXISTS library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE library;

-- 1. 图书类别表
CREATE TABLE IF NOT EXISTS BookCategory (
    category_id VARCHAR(20) PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL,
    category_desc TEXT,
    status VARCHAR(10) -- 如：可用、不可用
);

-- 2. 管理员表
CREATE TABLE IF NOT EXISTS Admin (
    admin_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    job_number VARCHAR(20) UNIQUE,
    phone VARCHAR(15),
    password VARCHAR(50) NOT NULL,
    permission_level VARCHAR(20)
);

-- 3. 读者表
CREATE TABLE IF NOT EXISTS Reader (
    reader_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    age INT,
    gender VARCHAR(5),
    id_card VARCHAR(18) UNIQUE,
    phone VARCHAR(15),
    register_date DATE,
    password VARCHAR(50) NOT NULL
);

-- 4. 图书表
CREATE TABLE IF NOT EXISTS Book (
    book_id VARCHAR(20) PRIMARY KEY,
    book_name VARCHAR(100) NOT NULL,
    author VARCHAR(50),
    publisher VARCHAR(100),
    isbn VARCHAR(20),
    stock_quantity INT DEFAULT 0,
    storage_date DATE,
    category_id VARCHAR(20),
    FOREIGN KEY (category_id) REFERENCES BookCategory(category_id)
);

-- 5. 借阅记录表
CREATE TABLE IF NOT EXISTS BorrowRecord (
    record_id VARCHAR(20) PRIMARY KEY,
    reader_id VARCHAR(20),
    book_id VARCHAR(20),
    borrow_date DATE NOT NULL,
    due_date DATE NOT NULL,
    actual_return_date DATE,
    status VARCHAR(20), -- 如：在借、已还、逾期
    FOREIGN KEY (reader_id) REFERENCES Reader(reader_id),
    FOREIGN KEY (book_id) REFERENCES Book(book_id)
);

-- 6. 罚款记录表
CREATE TABLE IF NOT EXISTS PenaltyRecord (
    penalty_id VARCHAR(20) PRIMARY KEY,
    record_id VARCHAR(20),
    reader_id VARCHAR(20),
    penalty_amount DECIMAL(10, 2),
    overdue_days INT,
    generate_date DATE,
    pay_date DATE,
    status VARCHAR(20), -- 如：未缴纳、已缴纳
    FOREIGN KEY (record_id) REFERENCES BorrowRecord(record_id),
    FOREIGN KEY (reader_id) REFERENCES Reader(reader_id)
);

-- 初始化数据：图书类别
INSERT INTO BookCategory (category_id, category_name, category_desc, status) VALUES
('CAT001', '计算机', '计算机科学与技术相关书籍', '可用'),
('CAT002', '文学', '文学作品、小说、散文等', '可用'),
('CAT003', '历史', '历史类书籍', '可用'),
('CAT004', '科学', '自然科学类书籍', '可用'),
('CAT005', '艺术', '艺术类书籍', '可用');

-- 初始化数据：管理员账号（初始密码：admin123）
INSERT INTO Admin (admin_id, name, job_number, phone, password, permission_level) VALUES
('ADMIN001', '系统管理员', 'A001', '13800138000', 'admin123', '超级管理员');

-- 初始化数据：测试读者（初始密码：reader123）
INSERT INTO Reader (reader_id, name, age, gender, id_card, phone, register_date, password) VALUES
('READER001', '张三', 25, '男', '110101199001011234', '13900139000', CURDATE(), 'reader123'),
('READER002', '李四', 30, '女', '110101199002022345', '13900139001', CURDATE(), 'reader123');

-- 初始化数据：测试图书
INSERT INTO Book (book_id, book_name, author, publisher, isbn, stock_quantity, storage_date, category_id) VALUES
('BOOK001', 'Java编程思想', 'Bruce Eckel', '机械工业出版社', '9787111213826', 10, CURDATE(), 'CAT001'),
('BOOK002', '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '9787111544937', 8, CURDATE(), 'CAT001'),
('BOOK003', '红楼梦', '曹雪芹', '人民文学出版社', '9787020002207', 15, CURDATE(), 'CAT002'),
('BOOK004', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '9787544253994', 12, CURDATE(), 'CAT002'),
('BOOK005', '中国通史', '吕思勉', '上海古籍出版社', '9787532556789', 5, CURDATE(), 'CAT003');

