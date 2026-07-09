package library.repository;

import library.exception.DatabaseException;
import library.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC repository for {@link User} (librarians/admins).
 */
public class UserRepository {

    /** Insert a new user and return the generated id. */
    public Integer save(User user) {
        try (Connection c = open()) {
            List<String> columns = new ArrayList<>();
            List<String> values = new ArrayList<>();

            columns.add("username");
            values.add(user.getUsername());
            columns.add("password");
            values.add(user.getPassword());

            if (tableHasColumn(c, "full_name")) {
                columns.add("full_name");
                values.add(user.getName());
            }
            if (tableHasColumn(c, "email")) {
                columns.add("email");
                values.add(user.getEmail());
            }
            if (tableHasColumn(c, "phone")) {
                columns.add("phone");
                values.add(user.getPhone());
            }
            if (tableHasColumn(c, "role")) {
                columns.add("role");
                values.add(user.getRole());
            }

            String placeholders = String.join(", ", java.util.Collections.nCopies(columns.size(), "?"));
            String sql = "INSERT INTO users (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")";

            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 0; i < values.size(); i++) {
                    ps.setString(i + 1, values.get(i));
                }
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        user.setId(id);
                        return id;
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save user " + user.getUsername() + ": " + e.getMessage(), e);
        }
    }

    /** Look up a user by username; used by the login screen. */
    public Optional<User> findByUsername(String username) {
        String sql = """
                SELECT *
                  FROM users
                 WHERE username = ?
                """;
        try (Connection c = open();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new User(
                        getIntOrDefault(rs, "id", 0),
                        getStringOrDefault(rs, "full_name", username),
                        getStringOrDefault(rs, "email", ""),
                        getStringOrDefault(rs, "phone", ""),
                        getStringOrDefault(rs, "username", username),
                        getStringOrDefault(rs, "password", ""),
                        getStringOrDefault(rs, "role", User.ROLE_LIBRARIAN)));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find user " + username + ": " + e.getMessage(), e);
        }
    }

    /** Return all users; used by the admin screen. */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY role, username";
        try (Connection c = open();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to list users: " + e.getMessage(), e);
        }
        return users;
    }

    private User map(ResultSet rs) throws SQLException {
        String username = getStringOrDefault(rs, "username", "");
        return new User(
                getIntOrDefault(rs, "id", 0),
                getStringOrDefault(rs, "full_name", username),
                getStringOrDefault(rs, "email", ""),
                getStringOrDefault(rs, "phone", ""),
                username,
                getStringOrDefault(rs, "password", ""),
                getStringOrDefault(rs, "role", User.ROLE_LIBRARIAN));
    }

    private String getStringOrDefault(ResultSet rs, String column, String fallback)
            throws SQLException {
        if (!hasColumn(rs, column)) {
            return fallback;
        }
        String value = rs.getString(column);
        return value == null ? fallback : value;
    }

    private int getIntOrDefault(ResultSet rs, String column, int fallback)
            throws SQLException {
        if (!hasColumn(rs, column)) {
            return fallback;
        }
        return rs.getInt(column);
    }

    private boolean hasColumn(ResultSet rs, String column) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        for (int i = 1; i <= meta.getColumnCount(); i++) {
            if (meta.getColumnLabel(i).equalsIgnoreCase(column)) {
                return true;
            }
        }
        return false;
    }

    private boolean tableHasColumn(Connection c, String column) throws SQLException {
        try (ResultSet rs = c.getMetaData().getColumns(c.getCatalog(), null, "users", column)) {
            if (rs.next()) {
                return true;
            }
        }
        try (ResultSet rs = c.getMetaData().getColumns(c.getCatalog(), null, "users", column.toUpperCase())) {
            return rs.next();
        }
    }

    private Connection open() throws SQLException {
        return library.config.DatabaseConfig.getConnection();
    }
}
