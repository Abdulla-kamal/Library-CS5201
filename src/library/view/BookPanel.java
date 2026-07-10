package library.view;

import library.exception.LibraryException;
import library.model.Book;
import library.service.BookService;
import library.util.BackgroundTask;
import library.util.FileLogger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Books tab: table view + search + add / edit / delete form.
 *
 * Technical concepts used:
 *   - Streams (via BookService)
 *   - Exception Handling (try/catch around every action)
 *   - BackgroundTask (Concurrency) for DB operations
 *   - Advanced String (via StringUtil inside BookService)
 */
public class BookPanel extends JPanel {

    private final BookService service = new BookService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "ISBN", "Title", "Author", "Category", "Total", "Avail"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField txtSearch = new JTextField(20);

    // Form fields
    private final JTextField txtIsbn = new JTextField(18);
    private final JTextField txtTitle = new JTextField(18);
    private final JTextField txtAuthor = new JTextField(18);
    private final JTextField txtCategory = new JTextField(18);
    private final JTextField txtCopies = new JTextField(6);
    private final JTextField txtAvail = new JTextField(6);

    private int editingId = -1;  // -1 = adding, >= 0 = editing

    public BookPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(buildSearchBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> onRowSelected());

        refreshTable();
    }

    // ── Search bar ──────────────────────────────────────────────

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));

        bar.add(new JLabel("Search:"));
        bar.add(txtSearch);

        JButton btnSearch = new JButton("Go");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");

        bar.add(btnSearch);
        bar.add(btnClear);
        bar.add(btnRefresh);

        btnSearch.addActionListener(e -> doSearch());
        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            refreshTable();
        });
        btnRefresh.addActionListener(e -> refreshTable());
        txtSearch.addActionListener(e -> doSearch());

        return bar;
    }

    private void doSearch() {
        String q = txtSearch.getText().trim();

        if (q.isEmpty()) {
            refreshTable();
            return;
        }

        BackgroundTask.run(() -> {
            try {
                List<Book> books = service.search(q);
                SwingUtilities.invokeLater(() -> populateTable(books));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    // ── Form panel ──────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Book Details"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 4, 3, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        addField(form, gc, row++, "ISBN:", txtIsbn, 0, 2);
        addField(form, gc, row++, "Title:", txtTitle, 0, 2);
        addField(form, gc, row++, "Author:", txtAuthor, 0, 2);
        addField(form, gc, row++, "Category:", txtCategory, 0, 2);
        addField(form, gc, row, "Total Copies:", txtCopies, 0, 1);
        addField(form, gc, row++, "Available:", txtAvail, 2, 1);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear Form");

        btns.add(btnAdd);
        btns.add(btnUpdate);
        btns.add(btnDelete);
        btns.add(btnClear);

        gc.gridx = 0;
        gc.gridy = row;
        gc.gridwidth = 4;
        form.add(btns, gc);

        btnAdd.addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnClear.addActionListener(e -> clearForm());

        return form;
    }

    private void addField(JPanel p, GridBagConstraints gc, int row,
                          String label, JTextField field, int colStart, int colSpan) {
        gc.gridx = colStart;
        gc.gridy = row;
        gc.gridwidth = 1;
        gc.weightx = 0;
        p.add(new JLabel(label), gc);

        gc.gridx = colStart + 1;
        gc.gridwidth = colSpan;
        gc.weightx = 1;
        p.add(field, gc);
    }

    // ── Table operations ────────────────────────────────────────

    private void refreshTable() {
        BackgroundTask.run(() -> {
            try {
                List<Book> books = service.listAll();
                SwingUtilities.invokeLater(() -> populateTable(books));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void populateTable(List<Book> books) {
        model.setRowCount(0);

        for (Book b : books) {
            model.addRow(new Object[]{
                    b.getId(),
                    b.getIsbn(),
                    b.getTitle(),
                    b.getAuthor(),
                    b.getCategory(),
                    b.getTotalCopies(),
                    b.getAvailable()
            });
        }
    }

    private void onRowSelected() {
        int row = table.getSelectedRow();

        if (row < 0) {
            return;
        }

        editingId = model.getValueAt(row, 0) instanceof Integer i ? i : -1;

        txtIsbn.setText(str(model.getValueAt(row, 1)));
        txtTitle.setText(str(model.getValueAt(row, 2)));
        txtAuthor.setText(str(model.getValueAt(row, 3)));
        txtCategory.setText(str(model.getValueAt(row, 4)));
        txtCopies.setText(str(model.getValueAt(row, 5)));
        txtAvail.setText(str(model.getValueAt(row, 6)));
    }

    // ── CRUD actions ────────────────────────────────────────────

    private void doAdd() {
        try {
            int copies = Integer.parseInt(txtCopies.getText().trim());
            String isbn = txtIsbn.getText().trim();
            String title = txtTitle.getText().trim();
            String author = txtAuthor.getText().trim();
            String category = txtCategory.getText().trim();

            BackgroundTask.run(() -> {
                try {
                    service.addBook(
                            isbn,
                            title,
                            author,
                            category,
                            copies
                    );

                    SwingUtilities.invokeLater(() -> {
                        clearForm();
                        refreshTable();
                    });

                } catch (LibraryException ex) {
                    SwingUtilities.invokeLater(() -> showError(ex));
                }
            });

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Total copies must be a number.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void doUpdate() {
        if (editingId < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a book row to update first.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            int copies = Integer.parseInt(txtCopies.getText().trim());
            int avail = Integer.parseInt(txtAvail.getText().trim());
            int id = editingId;
            String isbn = txtIsbn.getText().trim();
            String title = txtTitle.getText().trim();
            String author = txtAuthor.getText().trim();
            String category = txtCategory.getText().trim();

            BackgroundTask.run(() -> {
                try {
                    service.updateBook(
                            id,
                            isbn,
                            title,
                            author,
                            category,
                            copies,
                            avail
                    );

                    SwingUtilities.invokeLater(() -> {
                        clearForm();
                        refreshTable();
                    });

                } catch (LibraryException ex) {
                    SwingUtilities.invokeLater(() -> showError(ex));
                }
            });

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Copies fields must be numbers.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void doDelete() {
        if (editingId < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a book row to delete first.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete book with id " + editingId + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int id = editingId;

        BackgroundTask.run(() -> {
            try {
                service.deleteBook(id);

                SwingUtilities.invokeLater(() -> {
                    clearForm();
                    refreshTable();
                });

            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void clearForm() {
        editingId = -1;

        txtIsbn.setText("");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtCategory.setText("");
        txtCopies.setText("");
        txtAvail.setText("");

        table.clearSelection();
    }

    // ── Helpers ─────────────────────────────────────────────────

    private void showError(LibraryException ex) {
        FileLogger.error(ex.getMessage());

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString();
    }
}
