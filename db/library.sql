-- ============================================================================
--  Library Management System - MySQL Database Script
--  Run:  mysql -u root -p < db/library.sql
-- ============================================================================

DROP DATABASE IF EXISTS library_db;
CREATE DATABASE library_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE library_db;

-- ----------------------------------------------------------------------------
--  Users (librarians who log in)
-- ----------------------------------------------------------------------------
CREATE TABLE users (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,          -- SHA-256 hex
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(120) NOT NULL UNIQUE,
    phone        VARCHAR(20)  NOT NULL,
    role         ENUM('ADMIN','LIBRARIAN') NOT NULL DEFAULT 'LIBRARIAN',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
--  Members (library customers)
-- ----------------------------------------------------------------------------
CREATE TABLE members (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    email        VARCHAR(120) NOT NULL UNIQUE,
    phone        VARCHAR(20)  NOT NULL,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ----------------------------------------------------------------------------
--  Books
-- ----------------------------------------------------------------------------
CREATE TABLE books (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    isbn         VARCHAR(20)  NOT NULL UNIQUE,
    title        VARCHAR(200) NOT NULL,
    author       VARCHAR(120) NOT NULL,
    category     VARCHAR(60)  NOT NULL,
    total_copies INT          NOT NULL DEFAULT 1,
    available    INT          NOT NULL DEFAULT 1,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_books_total    CHECK (total_copies >= 0),
    CONSTRAINT chk_books_avail    CHECK (available    >= 0),
    CONSTRAINT chk_books_avail_le CHECK (available <= total_copies)
);

-- ----------------------------------------------------------------------------
--  Borrow records (link members to books)
-- ----------------------------------------------------------------------------
CREATE TABLE borrow_records (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    member_id    INT NOT NULL,
    book_id      INT NOT NULL,
    borrow_date  DATE NOT NULL,
    due_date     DATE NOT NULL,
    return_date  DATE NULL,
    status       ENUM('BORROWED','RETURNED') NOT NULL DEFAULT 'BORROWED',
    FOREIGN KEY (member_id) REFERENCES members(id)  ON DELETE CASCADE,
    FOREIGN KEY (book_id)   REFERENCES books(id)    ON DELETE CASCADE
);

-- ----------------------------------------------------------------------------
--  Seed data
-- ----------------------------------------------------------------------------
-- Default admin. Password = "admin123" (SHA-256 shown below).
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9',
 'System Administrator', 'admin@library.local', '+218 91 100 0001', 'ADMIN');

-- A second librarian. Password = "lib123".
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('librarian', '6518454a49ab2912238b510b2221f0fc1ce404986d3fb94bb34311ff6069d467',
 'Jane Librarian', 'librarian@library.local', '+218 92 100 0002', 'LIBRARIAN');

INSERT INTO members (name, email, phone) VALUES
('Alice Johnson', 'alice@example.com', '+218 91 234 5678'),
('Bob Smith',     'bob@example.com',   '+218 92 987 6543'),
('Carol King',    'carol@example.com', '+218 94 111 2233');

INSERT INTO books (isbn, title, author, category, total_copies, available) VALUES
('978-0132350884', 'Clean Code',              'Robert C. Martin', 'Programming', 3, 3),
('978-0134685991', 'Effective Java',          'Joshua Bloch',     'Programming', 2, 2),
('978-0201310054', 'Design Patterns',         'Erich Gamma',      'Programming', 2, 2),
('978-0061120084', 'To Kill a Mockingbird',   'Harper Lee',       'Fiction',     4, 4),
('978-0439708180', 'Harry Potter vol.1',      'J.K. Rowling',     'Fantasy',     5, 5);

-- Show what we created
SELECT 'USERS' AS table_name;   SELECT * FROM users;
SELECT 'MEMBERS' AS table_name; SELECT * FROM members;
SELECT 'BOOKS' AS table_name;   SELECT * FROM books;
