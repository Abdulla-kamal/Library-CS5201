package library.view;

import library.exception.LibraryException;
import library.model.Member;
import library.service.MemberService;
import library.util.BackgroundTask;
import library.util.FileLogger;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Members tab: table + search + add / edit / delete.
 *
 * Technical concepts: Exception Handling, BackgroundTask, Streams (via service).
 */
public class MemberPanel extends JPanel {

    private final MemberService service = new MemberService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Phone"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField txtSearch = new JTextField(20);

    // Form fields
    private final JTextField txtName  = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtPhone = new JTextField(18);

    private int editingId = -1;

    public MemberPanel() {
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
        bar.add(new JLabel("Search by name:"));
        bar.add(txtSearch);
        JButton btnSearch = new JButton("Go");
        bar.add(btnSearch);
        JButton btnClear = new JButton("Clear");
        bar.add(btnClear);
        JButton btnRefresh = new JButton("Refresh");
        bar.add(btnRefresh);

        btnSearch.addActionListener(e -> doSearch());
        btnClear.addActionListener(e -> { txtSearch.setText(""); refreshTable(); });
        btnRefresh.addActionListener(e -> refreshTable());
        txtSearch.addActionListener(e -> doSearch());
        return bar;
    }

    private void doSearch() {
        String q = txtSearch.getText().trim();
        if (q.isEmpty()) { refreshTable(); return; }
        BackgroundTask.run(() -> {
            try {
                List<Member> members = service.searchByName(q);
                SwingUtilities.invokeLater(() -> populateTable(members));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    // ── Form panel ──────────────────────────────────────────────

    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Member Details"));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 4, 3, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gc, 0, "Name:",  txtName);
        addField(form, gc, 1, "Email:", txtEmail);
        addField(form, gc, 2, "Phone:", txtPhone);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnAdd    = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear  = new JButton("Clear Form");
        btns.add(btnAdd); btns.add(btnUpdate); btns.add(btnDelete); btns.add(btnClear);

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        form.add(btns, gc);

        btnAdd.addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnClear.addActionListener(e -> clearForm());

        return form;
    }

    private void addField(JPanel p, GridBagConstraints gc, int row,
                          String label, JTextField field) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0; gc.gridwidth = 1;
        p.add(new JLabel(label), gc);
        gc.gridx = 1; gc.gridy = row; gc.weightx = 1; gc.gridwidth = 1;
        p.add(field, gc);
    }

    // ── Table ───────────────────────────────────────────────────

    private void refreshTable() {
        BackgroundTask.run(() -> {
            try {
                List<Member> members = service.listAll();
                SwingUtilities.invokeLater(() -> populateTable(members));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void populateTable(List<Member> members) {
        model.setRowCount(0);
        for (Member m : members) {
            model.addRow(new Object[]{m.getId(), m.getName(), m.getEmail(), m.getPhone()});
        }
    }

    private void onRowSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        editingId = model.getValueAt(row, 0) instanceof Integer i ? i : -1;
        txtName.setText(  str(model.getValueAt(row, 1)));
        txtEmail.setText( str(model.getValueAt(row, 2)));
        txtPhone.setText( str(model.getValueAt(row, 3)));
    }

    // ── CRUD ────────────────────────────────────────────────────

    private void doAdd() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        BackgroundTask.run(() -> {
            try {
                service.addMember(name, email, phone);
                SwingUtilities.invokeLater(() -> { clearForm(); refreshTable(); });
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void doUpdate() {
        if (editingId < 0) {
            JOptionPane.showMessageDialog(this, "Select a member row to update.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = editingId;
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        BackgroundTask.run(() -> {
            try {
                service.updateMember(id, name, email, phone);
                SwingUtilities.invokeLater(() -> { clearForm(); refreshTable(); });
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void doDelete() {
        if (editingId < 0) {
            JOptionPane.showMessageDialog(this, "Select a member row to delete.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete member with id " + editingId + "?", "Confirm",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int id = editingId;
        BackgroundTask.run(() -> {
            try {
                service.deleteMember(id);
                SwingUtilities.invokeLater(() -> { clearForm(); refreshTable(); });
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void clearForm() {
        editingId = -1;
        txtName.setText(""); txtEmail.setText(""); txtPhone.setText("");
        table.clearSelection();
    }

    private void showError(LibraryException ex) {
        FileLogger.error(ex.getMessage());
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }
}
