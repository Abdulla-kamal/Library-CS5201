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
('Carol King',    'carol@example.com', '+218 94 111 2233'),
('Omar Al-Masri', 'omar@example.com',  '+218 91 345 6721'),
('Sara Ben Salem','sara@example.com',  '+218 92 456 7832'),
('Yousef Khalil', 'yousef@example.com','+218 94 567 8943'),
('Mariam Nasser', 'mariam@example.com','+218 91 678 9054'),
('Ahmed Faraj',   'ahmed@example.com', '+218 92 789 0165'),
('Lina Dawood',   'lina@example.com',  '+218 94 890 1276'),
('Khaled Mansour','khaled@example.com','+218 91 901 2387'),
('Noor El-Hadi',  'noor@example.com',  '+218 92 012 3498'),
('Salma Idris',   'salma@example.com', '+218 94 123 4509');

INSERT INTO books (isbn, title, author, category, total_copies, available) VALUES
('978-0132350884', 'Clean Code',              'Robert C. Martin', 'Programming', 3, 3),
('978-0134685991', 'Effective Java',          'Joshua Bloch',     'Programming', 2, 2),
('978-0201310054', 'Design Patterns',         'Erich Gamma',      'Programming', 2, 2),
('978-0061120084', 'To Kill a Mockingbird',   'Harper Lee',       'Fiction',     4, 4),
('978-0439708180', 'Harry Potter vol.1',      'J.K. Rowling',     'Fantasy',     5, 5),
('978-0262033848', 'Introduction to Algorithms','Thomas H. Cormen','Computer Science', 3, 3),
('978-0131103627', 'The C Programming Language','Brian W. Kernighan','Programming', 2, 2),
('978-0596007126', 'Head First Design Patterns','Eric Freeman',   'Programming', 3, 3),
('978-0451524935', '1984',                    'George Orwell',    'Fiction',     4, 4),
('978-0743273565', 'The Great Gatsby',        'F. Scott Fitzgerald','Fiction',   3, 3),
('978-0547928227', 'The Hobbit',              'J.R.R. Tolkien',   'Fantasy',     4, 4),
('978-0618640157', 'The Lord of the Rings',   'J.R.R. Tolkien',   'Fantasy',     3, 3),
('978-0140449136', 'The Odyssey',             'Homer',            'Classics',    2, 2),
('978-0141439518', 'Pride and Prejudice',     'Jane Austen',      'Classics',    3, 3),
('978-0553380163', 'A Brief History of Time', 'Stephen Hawking',  'Science',     2, 2),
('978-0393356182', 'Astrophysics for People in a Hurry','Neil deGrasse Tyson','Science', 3, 3),
('978-0062316097', 'Sapiens',                 'Yuval Noah Harari','History',     3, 3),
('978-0307387899', 'The Road',                'Cormac McCarthy',  'Fiction',     2, 2),
('978-0307277671', 'The Road to Character',   'David Brooks',     'Self Development', 2, 2),
('978-0743269513', 'The 7 Habits of Highly Effective People','Stephen R. Covey','Self Development', 4, 4),
('978-0321125217', 'Domain-Driven Design',     'Eric Evans',       'Programming', 2, 2),
('978-0134494166', 'Clean Architecture',      'Robert C. Martin', 'Programming', 3, 3),
('978-1491950357', 'Building Microservices',  'Sam Newman',       'Computer Science', 2, 2),
('978-1617294945', 'Spring in Action',         'Craig Walls',      'Programming', 2, 2);

-- Borrowing history uses dates relative to the day the script is run, keeping
-- the overdue and active-loan reports useful at any time.
INSERT INTO borrow_records
    (member_id, book_id, borrow_date, due_date, return_date, status) VALUES
(1,  1, DATE_SUB(CURRENT_DATE, INTERVAL 70 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 56 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 58 DAY), 'RETURNED'),
(2,  4, DATE_SUB(CURRENT_DATE, INTERVAL 55 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 41 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 39 DAY), 'RETURNED'),
(3,  2, DATE_SUB(CURRENT_DATE, INTERVAL 44 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 31 DAY), 'RETURNED'),
(4, 11, DATE_SUB(CURRENT_DATE, INTERVAL 35 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 21 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 20 DAY), 'RETURNED'),
(5, 15, DATE_SUB(CURRENT_DATE, INTERVAL 25 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 11 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 13 DAY), 'RETURNED'),
(6,  6, DATE_SUB(CURRENT_DATE, INTERVAL 20 DAY), DATE_SUB(CURRENT_DATE, INTERVAL  6 DAY), NULL, 'BORROWED'),
(7,  9, DATE_SUB(CURRENT_DATE, INTERVAL 18 DAY), DATE_SUB(CURRENT_DATE, INTERVAL  4 DAY), NULL, 'BORROWED'),
(8, 14, DATE_SUB(CURRENT_DATE, INTERVAL 16 DAY), DATE_SUB(CURRENT_DATE, INTERVAL  2 DAY), NULL, 'BORROWED'),
(9, 18, DATE_SUB(CURRENT_DATE, INTERVAL 10 DAY), DATE_ADD(CURRENT_DATE, INTERVAL  4 DAY), NULL, 'BORROWED'),
(10,20, DATE_SUB(CURRENT_DATE, INTERVAL  7 DAY), DATE_ADD(CURRENT_DATE, INTERVAL  7 DAY), NULL, 'BORROWED'),
(11, 3, DATE_SUB(CURRENT_DATE, INTERVAL  3 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 11 DAY), NULL, 'BORROWED'),
(12, 5, DATE_SUB(CURRENT_DATE, INTERVAL  1 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 13 DAY), NULL, 'BORROWED'),
(1, 22, DATE_SUB(CURRENT_DATE, INTERVAL  5 DAY), DATE_ADD(CURRENT_DATE, INTERVAL  9 DAY), NULL, 'BORROWED');

-- Each active loan consumes one available copy.
UPDATE books b
SET b.available = b.total_copies - (
    SELECT COUNT(*)
    FROM borrow_records br
    WHERE br.book_id = b.id AND br.status = 'BORROWED'
);

-- Show what we created
SELECT 'USERS' AS table_name;   SELECT * FROM users;
SELECT 'MEMBERS' AS table_name; SELECT * FROM members;
SELECT 'BOOKS' AS table_name;   SELECT * FROM books;
SELECT 'BORROW RECORDS' AS table_name; SELECT * FROM borrow_records;
