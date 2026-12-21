-- 图书信息借阅管理系统
-- 数据库版本：MySQL 8.0.16 及以上
-- 适用于新建表；已有同名表不会被覆盖。

CREATE DATABASE IF NOT EXISTS jsp_web
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE jsp_web;

-- 读者表，兼用于用户注册和登录
CREATE TABLE IF NOT EXISTS readers (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '读者编号',
    username VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（明文）',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称',
    real_name VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    phone VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    email VARCHAR(254) DEFAULT NULL COMMENT '电子邮箱',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_readers_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='读者信息';

-- 图书表，数量按同一书目下的馆藏册数统计
CREATE TABLE IF NOT EXISTS books (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '图书编号',
    isbn VARCHAR(20) DEFAULT NULL COMMENT 'ISBN',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) NOT NULL COMMENT '作者',
    publisher VARCHAR(100) DEFAULT NULL COMMENT '出版社',
    publish_date DATE DEFAULT NULL COMMENT '出版日期',
    category VARCHAR(50) DEFAULT NULL COMMENT '图书分类',
    total_copies INT UNSIGNED NOT NULL DEFAULT 1 COMMENT '馆藏总册数',
    available_copies INT UNSIGNED NOT NULL DEFAULT 1 COMMENT '可借册数',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_books_isbn (isbn),
    CONSTRAINT chk_books_copies CHECK (available_copies <= total_copies)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='图书信息';

-- 借阅表，每条记录对应一次借书和归还
CREATE TABLE IF NOT EXISTS borrows (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '借阅编号',
    reader_id BIGINT UNSIGNED NOT NULL COMMENT '读者编号',
    book_id BIGINT UNSIGNED NOT NULL COMMENT '图书编号',
    borrow_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
    due_time DATETIME DEFAULT NULL COMMENT '应还时间',
    return_time DATETIME DEFAULT NULL COMMENT '实际归还时间',
    status ENUM('BORROWED', 'RETURNED') NOT NULL DEFAULT 'BORROWED' COMMENT '借阅状态',
    PRIMARY KEY (id),
    KEY idx_borrows_reader (reader_id),
    KEY idx_borrows_book (book_id),
    CONSTRAINT fk_borrows_reader FOREIGN KEY (reader_id)
        REFERENCES readers (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_borrows_book FOREIGN KEY (book_id)
        REFERENCES books (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_borrows_return CHECK (
        (status = 'BORROWED' AND return_time IS NULL)
        OR (status = 'RETURNED' AND return_time IS NOT NULL)
    ),
    CONSTRAINT chk_borrows_time CHECK (
        (due_time IS NULL OR due_time >= borrow_time)
        AND (return_time IS NULL OR return_time >= borrow_time)
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='借阅记录';

-- 分页查询示例，LIMIT 的两个参数分别为偏移量和每页条数
-- SELECT * FROM readers ORDER BY id LIMIT 0, 10;
-- SELECT COUNT(*) FROM readers;
-- SELECT * FROM books ORDER BY id LIMIT 0, 10;
-- SELECT COUNT(*) FROM books;

-- 借书时在同一事务内新增 borrows 记录并扣减 available_copies。
-- 还书时在同一事务内更新 return_time、status 并增加 available_copies。
-- 已有借阅记录的读者或图书受外键约束，删除时需先处理关联记录。
