-- 书架 Web 版 建库建表脚本
-- 用法： mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS bookshelf
    DEFAULT CHARACTER SET utf8mb4;

USE bookshelf;

DROP TABLE IF EXISTS book_author;
DROP TABLE IF EXISTS book;
DROP TABLE IF EXISTS author;

CREATE TABLE author (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_author_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE book (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    type       VARCHAR(10)  NOT NULL DEFAULT 'PAPER',
    price      DECIMAL(8,2) NOT NULL,
    pages      INT          NOT NULL,
    file_size  INT          DEFAULT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_book_price (price),
    CONSTRAINT book_chk_1 CHECK (price >= 0),
    CONSTRAINT book_chk_2 CHECK (pages > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE book_author (
    book_id   BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    PRIMARY KEY (book_id, author_id),
    KEY idx_author_id (author_id),
    CONSTRAINT book_author_ibfk_1 FOREIGN KEY (book_id)   REFERENCES book (id),
    CONSTRAINT book_author_ibfk_2 FOREIGN KEY (author_id) REFERENCES author (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 示例数据
INSERT INTO author (id, name) VALUES
    (1, '刘慈欣'),
    (2, '李淼'),
    (3, '余华'),
    (4, '路遥');

INSERT INTO book (id, name, type, price, pages, file_size) VALUES
    (1, '活着',            'PAPER', 45.00, 191, NULL),
    (2, '三体电子版',      'EBOOK', 19.90, 302, 5),
    (3, '平凡的世界',      'PAPER', 68.00, 402, NULL),
    (4, '三体Ⅱ·黑暗森林', 'EBOOK', 25.00, 400, 0),
    (5, '围城',            'PAPER', 25.00, 300, NULL);

INSERT INTO book_author (book_id, author_id) VALUES
    (1, 3),
    (2, 1),
    (2, 2),
    (4, 1);
