package library.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Sequential / flat-file persistence (the "Sequential Database" requirement).
 *
 * Every important action in the app (login, borrow, return, errors) is
 * appended as a single line to {@code logs/library.log}. The file is also
 * the canonical "backup" target: book exports are written as CSV here.
 *
 * Why sequential?
 *   - Logs are inherently append-only; a flat text file is the simplest and
 *     most inspectable backing store.
 *   - Demonstrates classic file handling: open, append, close.
 */
public final class FileLogger {

    /** Single path used everywhere. Created on demand. */
    public static final Path LOG_DIR  = Path.of("logs");
    public static final Path LOG_FILE = LOG_DIR.resolve("library.log");
    public static final Path BACKUP_FILE = LOG_DIR.resolve("books_backup.csv");

    private static final DateTimeFormatter TS =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        try {
            if (!Files.exists(LOG_DIR)) Files.createDirectories(LOG_DIR);
        } catch (IOException e) {
            // Logging must never break the app — fall back to stderr.
            System.err.println("[FileLogger] Could not create log dir: " + e.getMessage());
        }
    }

    private FileLogger() { }

    /** Append one timestamped line to the log file. */
    public static void log(String message) {
        String line = "[%s] %s".formatted(LocalDateTime.now().format(TS), message);
        try {
            Files.writeString(LOG_FILE, line + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("[FileLogger] write failed: " + e.getMessage());
        }
    }

    /** Convenience for error lines. */
    public static void error(String message) {
        log("ERROR " + message);
    }

    /**
     * Export a list of CSV rows to {@link #BACKUP_FILE} (overwrites).
     * Each row is a String[] of fields; this method quotes fields that
     * contain commas (Advanced String + Sequential DB combined).
     */
    public static void exportCsv(Path target, java.util.List<String[]> rows) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                String field = row[i] == null ? "" : row[i];
                if (field.contains(",") || field.contains("\"")) {
                    field = "\"" + field.replace("\"", "\"\"") + "\"";
                }
                sb.append(field);
                if (i < row.length - 1) sb.append(',');
            }
            sb.append(System.lineSeparator());
        }
        Files.writeString(target, sb.toString(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
}
