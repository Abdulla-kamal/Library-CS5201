package library.repository;

import library.exception.DatabaseException;
import library.model.Book;
import library.util.Cache;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for {@link Book}.
 *
 * Also demonstrates the {@link Cache} (Associative Database) by keeping the
 * most recently read books in memory so search/lookup doesn't always hit
 * the database.
 */
public class BookRepository implements Repository<Book, Integer> {

    /** In-memory associative cache: bookId -> Book. */
    private final Cache<Integer, Book> cache = new Cache<>();

    @Override
    public Integer save(Book b) {
        String sql = """
                INSERT INTO books (isbn, title, author, category, total_copies, available)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setString(4, b.getCategory());
            ps.setInt(5, b.getTotalCopies());
            ps.setInt(6, b.getAvailable());
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                int id = keys.getInt(1);
                b.setId(id);
                cache.put(id, b);
                return id;
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save book", e);
        }
    }

    @Override
    public boolean update(Book b) {
        String sql = """
                UPDATE books
                   SET isbn = ?, title = ?, author = ?, category = ?,
                       total_copies = ?, available = ?
                 WHERE id = ?
                """;
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, b.getIsbn());
            ps.setString(2, b.getTitle());
            ps.setString(3, b.getAuthor());
            ps.setString(4, b.getCategory());
            ps.setInt(5, b.getTotalCopies());
            ps.setInt(6, b.getAvailable());
            ps.setInt(7, b.getId());

            boolean ok = ps.executeUpdate() > 0;
            if (ok) cache.put(b.getId(), b);
            return ok;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update book " + b.getId(), e);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) cache.remove(id);
            return ok;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete book " + id, e);
        }
    }

    @Override
    public Optional<Book> findById(Integer id) {
        // 1. Try the cache first (Associative DB)
        Book cached = cache.get(id);
        if (cached != null) return Optional.of(cached);

        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Book b = map(rs);
                    cache.put(id, b);
                    return Optional.of(b);
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find book " + id, e);
        }
    }

    @Override
    public List<Book> findAll() {
        List<Book> all = new ArrayList<>();
        try (Connection c = open();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM books ORDER BY title")) {
            while (rs.next()) {
                Book b = map(rs);
                cache.put(b.getId(), b);
                all.add(b);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list books", e);
        }
        return all;
    }

    /** Free-text search across title / author / isbn / category. */
    public List<Book> search(String query) {
        List<Book> out = new ArrayList<>();
        String sql = """
                SELECT * FROM books
                 WHERE title    LIKE ?
                    OR author   LIKE ?
                    OR isbn     LIKE ?
                    OR category LIKE ?
                 ORDER BY title
                """;
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String like = "%" + query + "%";
            for (int i = 1; i <= 4; i++) ps.setString(i, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search books", e);
        }
        return out;
    }

    /** Update only the available-copy count (used by borrow / return). */
    public boolean updateAvailable(int bookId, int newAvailable) {
        String sql = "UPDATE books SET available = ? WHERE id = ?";
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, newAvailable);
            ps.setInt(2, bookId);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) {
                // Invalidate cache so the next findById reads fresh data.
                cache.remove(bookId);
            }
            return ok;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update availability", e);
        }
    }

    // ---- helpers ------------------------------------------------------------

    private Book map(ResultSet rs) throws SQLException {
        return new Book(
                rs.getInt("id"),
                rs.getString("isbn"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("category"),
                rs.getInt("total_copies"),
                rs.getInt("available"));
    }

    private Connection open() throws SQLException {
        return library.config.DatabaseConfig.getConnection();
    }
}
