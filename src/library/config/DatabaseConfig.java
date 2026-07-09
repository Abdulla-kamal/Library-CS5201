package library.config;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralised JDBC connection manager (the "JDBC" requirement).
 *
 * Connection settings are read from {@code db.properties} on the classpath
 * so credentials never end up hard-coded in source. A small pool of one
 * connection is enough for this desktop application; for each request we
 * open, use, close. {@link #testConnection()} is called at startup.
 */
public final class DatabaseConfig {

    /** Loaded once at class-load time. */
    private static final Properties PROPS = new Properties();

    static {
        // Read db.properties from the classpath or from the project lib folder.
        try (InputStream in = openProperties()) {
            if (in == null) {
                // Sensible fallback so the app still runs if the properties
                // file is missing — values match db/library.sql defaults.
                PROPS.setProperty("db.url",
                        "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC");
                PROPS.setProperty("db.user",     "root");
                PROPS.setProperty("db.password", "");
                PROPS.setProperty("db.driver",   "com.mysql.cj.jdbc.Driver");
            } else {
                PROPS.load(in);
            }
            // Make sure the driver class is loaded into the JVM.
            Class.forName(PROPS.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (Exception e) {
            // The app may still launch (login will fail with a clear message).
            System.err.println("[DatabaseConfig] init failed: " + e.getMessage());
        }
    }

    private DatabaseConfig() { }

    private static InputStream openProperties() throws Exception {
        InputStream resource = DatabaseConfig.class
                .getClassLoader()
                .getResourceAsStream("db.properties");
        if (resource != null) {
            return resource;
        }

        Path localFile = Path.of("lib", "db.properties");
        return Files.exists(localFile) ? Files.newInputStream(localFile) : null;
    }

    /** Open a fresh JDBC connection. Callers MUST close it (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }

    /** Ping the database; returns null on success or an error message. */
    public static String testConnection() {
        try (Connection c = getConnection()) {
            return c.isValid(3) ? null : "Connection not valid";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }
}
