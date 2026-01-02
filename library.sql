-- 1. 图书类别表
CREATE TABLE BookCategory (
    category_id VARCHAR(20) PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL,
    category_desc TEXT,
    status VARCHAR(10) -- 如：可用、不可用
);

-- 2. 管理员表
CREATE TABLE Admin (
    admin_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    job_number VARCHAR(20) UNIQUE,
    phone VARCHAR(15),
    password VARCHAR(50) NOT NULL,
    permission_level VARCHAR(20)
);

-- 3. 读者表
CREATE TABLE Reader (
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
CREATE TABLE Book (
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
CREATE TABLE BorrowRecord (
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
CREATE TABLE PenaltyRecord (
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