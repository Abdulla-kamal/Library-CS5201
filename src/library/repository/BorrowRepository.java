package library.repository;

import library.exception.DatabaseException;
import library.model.BorrowRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for {@link BorrowRecord}.
 *
 * Also handles the atomic borrow/return UPDATE that decrements/increments
 * the book's available-copies count in the same transaction.
 */
public class BorrowRepository {

    /**
     * Atomic "borrow" operation:
     *   1. insert a BORROWED row
     *   2. decrement books.available
     * Both inside one transaction so they succeed or fail together.
     */
    public int borrow(int memberId, int bookId, Date borrowDate, Date dueDate) {
        Connection c = null;
        try {
            c = open();
            c.setAutoCommit(false);
            try (PreparedStatement ins = c.prepareStatement(
                    """
                    INSERT INTO borrow_records (member_id, book_id, borrow_date, due_date, status)
                    VALUES (?, ?, ?, ?, 'BORROWED')
                    """, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement dec = c.prepareStatement(
                         "UPDATE books SET available = available - 1 WHERE id = ? AND available > 0")) {

                ins.setInt(1, memberId);
                ins.setInt(2, bookId);
                ins.setDate(3, borrowDate);
                ins.setDate(4, dueDate);
                ins.executeUpdate();

                dec.setInt(1, bookId);
                int updated = dec.executeUpdate();
                if (updated == 0) {
                    // No copy was available -> roll everything back.
                    c.rollback();
                    throw new SQLException("No available copy for book " + bookId);
                }

                c.commit();
                try (ResultSet keys = ins.getGeneratedKeys()) {
                    return keys.next() ? keys.getInt(1) : -1;
                }
            }
        } catch (SQLException e) {
            silentlyRollback(c);
            throw new DatabaseException("Borrow failed", e);
        } finally {
            silentlyClose(c);
        }
    }

    /**
     * Atomic "return" operation:
     *   1. mark the record RETURNED with today's date
     *   2. increment books.available
     */
    public boolean returnBook(int borrowId) {
        Connection c = null;
        try {
            c = open();
            c.setAutoCommit(false);
            try (PreparedStatement ret = c.prepareStatement(
                    """
                    UPDATE borrow_records
                       SET return_date = CURDATE(), status = 'RETURNED'
                     WHERE id = ? AND status = 'BORROWED'
                    """);
                 PreparedStatement inc = c.prepareStatement(
                         "UPDATE books SET available = available + 1 WHERE id = " +
                                 "(SELECT book_id FROM borrow_records WHERE id = ?)")) {

                ret.setInt(1, borrowId);
                int updated = ret.executeUpdate();
                if (updated == 0) {
                    c.rollback();
                    return false;     // already returned or not found
                }

                inc.setInt(1, borrowId);
                inc.executeUpdate();

                c.commit();
                return true;
            }
        } catch (SQLException e) {
            silentlyRollback(c);
            throw new DatabaseException("Return failed", e);
        } finally {
            silentlyClose(c);
        }
    }

    /** Currently active loans (status = BORROWED), with member + book names. */
    public List<BorrowRecord> findActive() {
        return queryList("""
                SELECT br.id, br.member_id, br.book_id, br.borrow_date, br.due_date,
                       br.return_date, br.status,
                       m.name  AS member_name,
                       b.title AS book_title
                  FROM borrow_records br
                  JOIN members m ON m.id = br.member_id
                  JOIN books   b ON b.id = br.book_id
                 WHERE br.status = 'BORROWED'
                 ORDER BY br.due_date
                """);
    }

    /** Full history, newest first. */
    public List<BorrowRecord> findAllHistory() {
        return queryList("""
                SELECT br.id, br.member_id, br.book_id, br.borrow_date, br.due_date,
                       br.return_date, br.status,
                       m.name  AS member_name,
                       b.title AS book_title
                  FROM borrow_records br
                  JOIN members m ON m.id = br.member_id
                  JOIN books   b ON b.id = br.book_id
                 ORDER BY br.borrow_date DESC
                """);
    }

    /** Active loans for a single member (used to prevent double-borrow). */
    public List<BorrowRecord> findActiveByMember(int memberId) {
        List<BorrowRecord> out = new ArrayList<>();
        String sql = """
                SELECT br.id, br.member_id, br.book_id, br.borrow_date, br.due_date,
                       br.return_date, br.status,
                       m.name  AS member_name,
                       b.title AS book_title
                  FROM borrow_records br
                  JOIN members m ON m.id = br.member_id
                  JOIN books   b ON b.id = br.book_id
                 WHERE br.status = 'BORROWED' AND br.member_id = ?
                 ORDER BY br.due_date
                """;
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list member loans", e);
        }
        return out;
    }

    public Optional<BorrowRecord> findById(int id) {
        String sql = """
                SELECT br.id, br.member_id, br.book_id, br.borrow_date, br.due_date,
                       br.return_date, br.status,
                       m.name  AS member_name,
                       b.title AS book_title
                  FROM borrow_records br
                  JOIN members m ON m.id = br.member_id
                  JOIN books   b ON b.id = br.book_id
                 WHERE br.id = ?
                """;
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find borrow record " + id, e);
        }
    }

    // ---- helpers ------------------------------------------------------------

    private List<BorrowRecord> queryList(String sql) {
        List<BorrowRecord> out = new ArrayList<>();
        try (Connection c = open();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) out.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Borrow query failed", e);
        }
        return out;
    }

    private BorrowRecord map(ResultSet rs) throws SQLException {
        BorrowRecord r = new BorrowRecord();
        r.setId(rs.getInt("id"));
        r.setMemberId(rs.getInt("member_id"));
        r.setBookId(rs.getInt("book_id"));
        Date bd = rs.getDate("borrow_date");
        Date dd = rs.getDate("due_date");
        Date rd = rs.getDate("return_date");
        if (bd != null) r.setBorrowDate(bd.toLocalDate());
        if (dd != null) r.setDueDate(dd.toLocalDate());
        if (rd != null) r.setReturnDate(rd.toLocalDate());
        r.setStatus(rs.getString("status"));
        r.setMemberName(rs.getString("member_name"));
        r.setBookTitle(rs.getString("book_title"));
        return r;
    }

    private Connection open() throws SQLException {
        return library.config.DatabaseConfig.getConnection();
    }

    private void silentlyRollback(Connection c) {
        if (c == null) return;
        try { c.rollback(); } catch (SQLException ignore) { }
    }

    private void silentlyClose(Connection c) {
        if (c == null) return;
        try { c.setAutoCommit(true); c.close(); } catch (SQLException ignore) { }
    }
}
