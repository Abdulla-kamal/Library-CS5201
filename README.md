# Library Management System - Java Swing / MySQL OOP Project

This is a Java 17+ desktop application for a university OOP course. It uses
Java Swing for the UI and MySQL through JDBC for persistence. It does not use
Servlets or any web framework.

## Main Features

- Login for librarians/admins
- Admin-only tab to add new librarian accounts
- Add, edit, delete, and search books
- Add, edit, delete, and search members
- Borrow books and return books
- Generate reports for categories, active loans, overdue books, and borrow stats
- Export the book catalog to CSV
- Append activity logs to a text file

## Prerequisites

- JDK 17 or newer
- MySQL Server 8.0 or newer
- MySQL Connector/J and FlatLaf, already included under `lib/`
- IntelliJ IDEA or a terminal

## Database Setup

Run the SQL script:

```bash
mysql -u root -p < db/library.sql
```

If your MySQL server uses a non-default port, pass it explicitly:

```bash
mysql -h localhost -P 3307 -u root -p < db/library.sql
```

Then edit `lib/db.properties` so it matches your local MySQL server:

```properties
db.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC
db.user=root
db.password=your_password_here
db.driver=com.mysql.cj.jdbc.Driver
```

Default login accounts after running `db/library.sql`:

| Username | Password | Role |
| --- | --- | --- |
| `admin` | `admin123` | ADMIN |
| `librarian` | `lib123` | LIBRARIAN |

Admins see one extra `Admin` tab where they can create librarian accounts.
Librarians see only the normal library operation tabs.

## Compile and Run

### IntelliJ IDEA

1. Open this project folder.
2. Make sure `src` is marked as a Sources Root.
3. Add `lib/mysql-connector-j-9.7.0.jar` as a project library if IntelliJ has
   not already detected it.
4. Run `src/library/view/Main.java`.

### Windows PowerShell

```powershell
$classes = "build\classes"
New-Item -ItemType Directory -Force $classes | Out-Null
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 --module-path "lib\flatlaf-3.7.2.jar" -cp "lib\mysql-connector-j-9.7.0.jar;lib" -d $classes $files
java -cp "$classes;lib\*;lib" library.view.Main
```

### macOS / Linux

```bash
mkdir -p build/classes
javac --release 17 -cp "lib/mysql-connector-j-9.7.0.jar:lib" -d build/classes $(find src -name "*.java")
java -cp "build/classes:lib/mysql-connector-j-9.7.0.jar:lib" library.view.Main
```

## Project Structure

```text
Library-CS5201-master/
|-- db/
|   `-- library.sql
|-- lib/
|   |-- db.properties
|   `-- mysql-connector-j-9.7.0.jar
|-- logs/
|   `-- library.log
|-- src/
|   |-- module-info.java
|   `-- library/
|       |-- config/
|       |   `-- DatabaseConfig.java
|       |-- exception/
|       |   |-- LibraryException.java
|       |   |-- ValidationException.java
|       |   |-- NotFoundException.java
|       |   |-- DatabaseException.java
|       |   |-- BusinessRuleException.java
|       |   `-- AuthenticationException.java
|       |-- model/
|       |   |-- Person.java
|       |   |-- User.java
|       |   |-- Member.java
|       |   |-- Book.java
|       |   `-- BorrowRecord.java
|       |-- repository/
|       |   |-- Repository.java
|       |   |-- UserRepository.java
|       |   |-- BookRepository.java
|       |   |-- MemberRepository.java
|       |   `-- BorrowRepository.java
|       |-- service/
|       |   |-- BookService.java
|       |   |-- MemberService.java
|       |   |-- UserService.java
|       |   `-- BorrowService.java
|       |-- util/
|       |   |-- Validator.java
|       |   |-- StringUtil.java
|       |   |-- PasswordHasher.java
|       |   |-- FileLogger.java
|       |   |-- Cache.java
|       |   `-- BackgroundTask.java
|       `-- view/
|           |-- Main.java
|           |-- LoginFrame.java
|           |-- MainFrame.java
|           |-- AdminPanel.java
|           |-- BookPanel.java
|           |-- MemberPanel.java
|           |-- BorrowPanel.java
|           `-- ReportPanel.java
`-- README.md
```

## OOP Concepts Used

| Concept | Where it appears |
| --- | --- |
| Classes and Objects | Models, repositories, services, utilities, and Swing panels |
| Encapsulation | Private fields with getters/setters in `Book`, `Member`, `User`, and `BorrowRecord` |
| Inheritance | `Member extends Person`, `User extends Person`; custom exceptions extend `LibraryException` |
| Polymorphism | `Person.describe()` is overridden by `Member` and `User` |
| Abstraction | `Person` is abstract; `Repository<T,K>` hides persistence details |
| Interfaces | `Repository<T,K>` is implemented by book and member repositories |

## Required Technical Concepts

This project includes all 10 requested concepts, so it comfortably satisfies
the "at least 8" requirement.

| Concept | Files |
| --- | --- |
| JDBC | `DatabaseConfig`, all repository classes |
| Sequential database / file handling | `FileLogger`, `ReportPanel`, `logs/library.log`, CSV export |
| Associative database | `Cache<K,V>` backed by `ConcurrentHashMap`; used by `BookRepository` and `LoginFrame` |
| Regex | `Validator` validates email, phone, ISBN, username, and password |
| Advanced String | `StringUtil`, `PasswordHasher`, CSV export, report formatting |
| Exception Handling | Custom exceptions in `library.exception`; UI/service try-catch blocks |
| Generics | `Repository<T,K>` and `Cache<K,V>` |
| Streams | `BookService`, `MemberService`, `BorrowService`, `StringUtil` |
| Concurrency Utilities | `BackgroundTask` uses `ExecutorService`, `ThreadFactory`, `AtomicInteger` |
| Modules / packages | `module-info.java` plus organized packages under `library.*` |

## Database Tables

The SQL script creates:

- `users`
- `members`
- `books`
- `borrow_records`

The `users` table includes `email` and `phone` because `UserRepository` maps
those columns into the `User` model.

Member and user phone numbers use Libyan mobile format. The forms accept local
format such as `0912345678` and international format such as
`+218 91 234 5678`, then store the number as `+218 XX XXX XXXX`.

## Submission Notes

Submit the whole folder, including:

- `src/` for full Java source code
- `db/library.sql` for the MySQL database script
- `lib/db.properties` for database connection settings
- `lib/mysql-connector-j-9.7.0.jar` for JDBC
- `README.md` for setup, structure, and concept explanation
