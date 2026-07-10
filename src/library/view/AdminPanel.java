package library.view;

import library.exception.LibraryException;
import library.model.User;
import library.service.UserService;
import library.util.BackgroundTask;
import library.util.FileLogger;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

/**
 * Admin-only tab for creating librarian accounts.
 */
public class AdminPanel extends JPanel {

    private final UserService service = new UserService();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Username", "Full Name", "Email", "Phone", "Role"}, 0) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JTextField txtFullName = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtPhone = new JTextField(18);

    public AdminPanel() {
        setLayout(new BorderLayout(14, 14));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);

        refreshTable();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(javax.swing.BorderFactory.createTitledBorder("Add Librarian"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(3, 4, 3, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gc, 0, 0, "Username:", txtUsername);
        addField(form, gc, 0, 2, "Password:", txtPassword);
        addField(form, gc, 1, 0, "Full Name:", txtFullName);
        addField(form, gc, 1, 2, "Email:", txtEmail);
        addField(form, gc, 2, 0, "Libyan Phone:", txtPhone);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnAdd = new JButton("Add Librarian");
        JButton btnClear = new JButton("Clear");
        JButton btnRefresh = new JButton("Refresh");
        buttons.add(btnAdd);
        buttons.add(btnClear);
        buttons.add(btnRefresh);

        gc.gridx = 0;
        gc.gridy = 3;
        gc.gridwidth = 4;
        form.add(buttons, gc);

        btnAdd.addActionListener(e -> addLibrarian());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> refreshTable());

        return form;
    }

    private void addField(JPanel panel, GridBagConstraints gc, int row, int col,
                          String label, JTextField field) {
        gc.gridx = col;
        gc.gridy = row;
        gc.gridwidth = 1;
        gc.weightx = 0;
        panel.add(new JLabel(label), gc);

        gc.gridx = col + 1;
        gc.weightx = 1;
        panel.add(field, gc);
    }

    private void addLibrarian() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        BackgroundTask.run(() -> {
            try {
                service.addLibrarian(username, password, fullName, email, phone);
                SwingUtilities.invokeLater(() -> {
                    clearForm();
                    refreshTable();
                    JOptionPane.showMessageDialog(this,
                            "Librarian account created.",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void refreshTable() {
        BackgroundTask.run(() -> {
            try {
                List<User> librarians = service.listLibrarians();
                SwingUtilities.invokeLater(() -> populateTable(librarians));
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> showError(ex));
            }
        });
    }

    private void populateTable(List<User> librarians) {
        model.setRowCount(0);
        for (User user : librarians) {
            model.addRow(new Object[]{
                    user.getId(),
                    user.getUsername(),
                    user.getName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getRole()
            });
        }
    }

    private void clearForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtFullName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
    }

    private void showError(LibraryException ex) {
        FileLogger.error(ex.getMessage());
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
