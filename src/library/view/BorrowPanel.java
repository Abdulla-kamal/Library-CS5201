package library.view;

import library.exception.LibraryException;
import library.model.BorrowRecord;
import library.model.Book;
import library.model.Member;
import library.service.BookService;
import library.service.BorrowService;
import library.service.MemberService;
import library.util.BackgroundTask;
import library.util.FileLogger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Borrow / Return tab: two sub-sections.
 *
 * Top:    Borrow form (select member + book, click Borrow).
 * Bottom: Table of active loans with a "Return" button.
 *
 * Demonstrates Exception Handling, BackgroundTask, Streams (via service).
 */
public class BorrowPanel extends JPanel {

    private final BorrowService borrowService = new BorrowService();
    private final BookService bookService = new BookService();
    private final MemberService memberService = new MemberService();

    private final JComboBox<Member> cmbMembers = new JComboBox<>();
    private final JComboBox<Book> cmbBooks = new JComboBox<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Member", "Book", "Borrow Date", "Due Date", "Overdue?"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public BorrowPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        add(buildBorrowForm(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        refresh();
    }

    // ── Borrow form ─────────────────────────────────────────────

    private JPanel buildBorrowForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Borrow a Book"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 6, 4, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0;
        gc.gridy = 0;
        gc.weightx = 0;
        form.add(new JLabel("Member:"), gc);

        gc.gridx = 1;
        gc.gridy = 0;
        gc.weightx = 1;
        cmbMembers.setPrototypeDisplayValue(new Member(0, "XXXXXXXXXXXXXX", "x@x.com", "000"));
        form.add(cmbMembers, gc);

        gc.gridx = 2;
        gc.gridy = 0;
        gc.weightx = 0;
        form.add(new JLabel("Book:"), gc);

        gc.gridx = 3;
        gc.gridy = 0;
        gc.weightx = 1;
        cmbBooks.setPrototypeDisplayValue(new Book(0, "XXXX", "XXXXXXXXXXXXXX", "XXX", "XXX", 1, 1));
        form.add(cmbBooks, gc);

        gc.gridx = 4;
        gc.gridy = 0;
        gc.weightx = 0;
        JButton btnBorrow = new JButton("Borrow");
        btnBorrow.setFont(new Font("SansSerif", Font.BOLD, 13));
        form.add(btnBorrow, gc);

        gc.gridx = 5;
        gc.gridy = 0;
        JButton btnReturn = new JButton("Return Selected");
        btnReturn.setFont(new Font("SansSerif", Font.BOLD, 13));
        form.add(btnReturn, gc);

        gc.gridx = 6;
        gc.gridy = 0;
        JButton btnRefresh = new JButton("Refresh");
        form.add(btnRefresh, gc);

        btnBorrow.addActionListener(e -> doBorrow());
        btnReturn.addActionListener(e -> doReturn());
        btnRefresh.addActionListener(e -> refresh());

        return form;
    }

    // ── Actions ─────────────────────────────────────────────────

    private void doBorrow() {
        Member m = (Member) cmbMembers.getSelectedItem();
        Book b = (Book) cmbBooks.getSelectedItem();

        if (m == null || b == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a member and a book.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int memberId = m.getId();
        int bookId = b.getId();

        BackgroundTask.run(() -> {
            try {
                borrowService.borrowBook(memberId, bookId);
                SwingUtilities.invokeLater(this::refresh);
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void doReturn() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a loan record to return.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int borrowId = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Return this book?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        // Corrected line
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        BackgroundTask.run(() -> {
            try {
                borrowService.returnBook(borrowId);
                SwingUtilities.invokeLater(this::refresh);
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    // ── Table refresh ───────────────────────────────────────────

    private void refresh() {
        BackgroundTask.run(() -> {
            try {
                List<Member> members = memberService.listAll();
                List<Book> books = bookService.listAvailable();
                List<BorrowRecord> active = borrowService.listActiveLoans();

                SwingUtilities.invokeLater(() -> {
                    cmbMembers.removeAllItems();
                    for (Member m : members) {
                        cmbMembers.addItem(m);
                    }

                    cmbBooks.removeAllItems();
                    for (Book b : books) {
                        cmbBooks.addItem(b);
                    }

                    model.setRowCount(0);
                    for (BorrowRecord r : active) {
                        model.addRow(new Object[]{
                                r.getId(),
                                r.getMemberName(),
                                r.getBookTitle(),
                                r.getBorrowDate().format(FMT),
                                r.getDueDate().format(FMT),
                                r.isOverdue() ? "YES" : "no"
                        });
                    }
                });
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void showError(LibraryException ex) {
        FileLogger.error(ex.getMessage());

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
