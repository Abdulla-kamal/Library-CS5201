package library.view;

import library.exception.LibraryException;
import library.model.Book;
import library.model.BorrowRecord;
import library.service.BookService;
import library.service.BorrowService;
import library.util.BackgroundTask;
import library.util.FileLogger;
import library.util.StringUtil;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Reports tab: read-only summaries + CSV export.
 *
 * Demonstrates:
 *   - Streams  (all summaries come from service-layer stream pipelines)
 *   - Sequential Database (CSV export via FileLogger.exportCsv)
 *   - Concurrency (BackgroundTask for report generation)
 *   - Advanced String (StringBuilder for report text, StringUtil helpers)
 */
public class ReportPanel extends JPanel {

    private final BookService   bookService   = new BookService();
    private final BorrowService borrowService = new BorrowService();

    private final JTextArea txtReport = new JTextArea();
    private final JButton btnCategorySummary = new JButton("Book Categories");
    private final JButton btnActiveLoans    = new JButton("Active Loans Summary");
    private final JButton btnOverdue        = new JButton("Overdue Books");
    private final JButton btnBorrowStats    = new JButton("Borrow Statistics");
    private final JButton btnExportCsv      = new JButton("Export Books to CSV");

    public ReportPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // Button bar
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bar.add(btnCategorySummary);
        bar.add(btnActiveLoans);
        bar.add(btnOverdue);
        bar.add(btnBorrowStats);
        bar.add(btnExportCsv);
        add(bar, BorderLayout.NORTH);

        // Report area
        txtReport.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtReport.setEditable(false);
        add(new JScrollPane(txtReport), BorderLayout.CENTER);

        // Listeners
        btnCategorySummary.addActionListener(e -> showCategorySummary());
        btnActiveLoans.addActionListener(e -> showActiveLoans());
        btnOverdue.addActionListener(e -> showOverdue());
        btnBorrowStats.addActionListener(e -> showBorrowStats());
        btnExportCsv.addActionListener(e -> doExportCsv());
    }

    // ── Report generators ───────────────────────────────────────

    /**
     * Uses Streams (groupingBy) inside BookService.
     * Advanced String: builds a header with StringBuilder.
     */
    private void showCategorySummary() {
        txtReport.setText("Generating...");
        BackgroundTask.run(() -> {
            try {
                String summary = bookService.getCategorySummary();
                // Advanced String: StringBuilder to assemble the final report
                StringBuilder sb = new StringBuilder();
                sb.append("=== Book Category Summary ===\n\n");
                sb.append(summary);
                sb.append("\n\nReport generated at: ")
                  .append(java.time.LocalDateTime.now()
                          .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                SwingUtilities.invokeLater(() -> txtReport.setText(sb.toString()));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    /** Uses Streams (groupingBy) inside BorrowService. */
    private void showActiveLoans() {
        txtReport.setText("Generating...");
        BackgroundTask.run(() -> {
            try {
                String summary = borrowService.getActiveLoansSummary();
                StringBuilder sb = new StringBuilder();
                sb.append("=== Active Loans per Member ===\n\n");
                sb.append(summary);
                SwingUtilities.invokeLater(() -> txtReport.setText(sb.toString()));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    /**
     * Uses Streams (filter + sorted) inside BorrowService.
     * Advanced String: StringUtil.truncate for display, StringUtil.initials.
     */
    private void showOverdue() {
        txtReport.setText("Generating...");
        BackgroundTask.run(() -> {
            try {
                List<BorrowRecord> overdue = borrowService.listOverdue();
                // Advanced String: StringBuilder to format each row
                StringBuilder sb = new StringBuilder();
                sb.append("=== Overdue Books (").append(overdue.size()).append(") ===\n\n");
                if (overdue.isEmpty()) {
                    sb.append("  No overdue books at this time.\n");
                } else {
                    for (BorrowRecord r : overdue) {
                        // Advanced String: StringUtil.truncate keeps lines short
                        sb.append(String.format("  %-30s  by %-20s  due: %s%n",
                                StringUtil.truncate(r.getBookTitle(), 30),
                                StringUtil.truncate(r.getMemberName(), 20),
                                r.getDueDate()));
                    }
                }
                SwingUtilities.invokeLater(() -> txtReport.setText(sb.toString()));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    /** Uses Streams (partitioningBy / count) inside BorrowService. */
    private void showBorrowStats() {
        txtReport.setText("Generating...");
        BackgroundTask.run(() -> {
            try {
                String stats = borrowService.getBorrowStatsByStatus();
                StringBuilder sb = new StringBuilder();
                sb.append("=== Borrow / Return Statistics ===\n\n");
                sb.append(stats);
                SwingUtilities.invokeLater(() -> txtReport.setText(sb.toString()));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    /**
     * Sequential Database: exports book data to a CSV file via FileLogger.
     * Advanced String: CSV quoting is done inside FileLogger.exportCsv.
     */
    private void doExportCsv() {
        BackgroundTask.run(() -> {
            try {
                // Streams: exportCsvRows uses stream().map().collect()
                List<String[]> rows = bookService.exportCsvRows();

                // Add header row
                String[] header = {"ID", "ISBN", "Title", "Author", "Category", "Total", "Available"};
                rows.add(0, header);

                Path target = FileLogger.BACKUP_FILE;
                library.util.FileLogger.exportCsv(target, rows);

                FileLogger.log("Books exported to CSV: " + target);

                SwingUtilities.invokeLater(() ->
                        txtReport.setText("=== CSV Export ===\n\n"
                                + "Books exported successfully to:\n  " + target.toAbsolutePath()
                                + "\n\nTotal rows: " + (rows.size() - 1)));
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this,
                                "Export failed: " + ex.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE));
            }
        });
    }

    private void showError(LibraryException ex) {
        FileLogger.error(ex.getMessage());
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
