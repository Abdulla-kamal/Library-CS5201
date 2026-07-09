package library.view;

import library.exception.AuthenticationException;
import library.exception.LibraryException;
import library.model.User;
import library.repository.UserRepository;
import library.util.BackgroundTask;
import library.util.Cache;
import library.util.FileLogger;
import library.util.PasswordHasher;
import library.util.Validator;

import javax.swing.*;
import java.awt.*;

/**
 * Login screen: username + password form.
 *
 * Demonstrates:
 *   - Exception Handling  (try/catch around authentication)
 *   - Cache (Associative DB)  to remember the last username
 *   - BackgroundTask (Concurrency)  for the DB call
 *   - Regex  via Validator for input trimming
 */
public class LoginFrame extends JFrame {

    private final JTextField  txtUser = new JTextField(20);
    private final JPasswordField txtPass = new JPasswordField(20);
    private final JLabel     lblStatus = new JLabel(" ", SwingConstants.CENTER);
    private final JButton    btnLogin  = new JButton("Login");

    /** Cache last-username so the field is pre-filled on next run. */
    private final Cache<String, String> prefs = new Cache<>();

    public LoginFrame() {
        super("Library System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 260);
        setLocationRelativeTo(null);
        setResizable(false);

        // Pre-fill from cache
        String lastUser = prefs.get("lastUsername");
        if (lastUser != null) txtUser.setText(lastUser);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        JLabel title = new JLabel("Library Management System", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        panel.add(title, gc);

        // Username
        gc.gridwidth = 1; gc.gridy = 1;
        panel.add(new JLabel("Username:"), gc);
        gc.gridx = 1;
        panel.add(txtUser, gc);

        // Password
        gc.gridx = 0; gc.gridy = 2;
        panel.add(new JLabel("Password:"), gc);
        gc.gridx = 1;
        panel.add(txtPass, gc);

        // Status label
        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        lblStatus.setForeground(Color.RED);
        panel.add(lblStatus, gc);

        // Login button
        gc.gridy = 4;
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(btnLogin, gc);

        add(panel);

        // Enter key triggers login
        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> attemptLogin());
    }

    private void attemptLogin() {
        String username = txtUser.getText().trim();
        char[] pwChars  = txtPass.getPassword();
        String password  = new String(pwChars);

        // Clear sensitive data from memory
        java.util.Arrays.fill(pwChars, '\0');

        if (username.isBlank() || password.isBlank()) {
            lblStatus.setText("Please enter both username and password.");
            return;
        }

        try {
            Validator.requireUsername(username);
            Validator.requirePassword(password);
        } catch (LibraryException ex) {
            lblStatus.setText(ex.getMessage());
            txtPass.setText("");
            return;
        }

        lblStatus.setText("Connecting...");
        btnLogin.setEnabled(false);

        // Concurrency: run DB call off the EDT via BackgroundTask
        BackgroundTask.run(() -> {
            try {
                UserRepository userRepo = new UserRepository();
                User user = userRepo.findByUsername(username)
                        .orElseThrow(() ->
                                new AuthenticationException("Unknown user: " + username));

                if (!PasswordHasher.matches(password, user.getPassword())) {
                    throw new AuthenticationException("Wrong password.");
                }

                // Cache the username for next time (Associative DB)
                prefs.put("lastUsername", username);

                FileLogger.log("Login success: " + username + " (" + user.getRole() + ")");

                // Return the authenticated user to the EDT
                SwingUtilities.invokeLater(() -> openMainFrame(user));

            } catch (AuthenticationException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText(ex.getMessage());
                    txtPass.setText("");
                    btnLogin.setEnabled(true);
                });
                FileLogger.error("Login failed: " + username);
            } catch (LibraryException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("DB error: " + ex.getMessage());
                    btnLogin.setEnabled(true);
                });
                FileLogger.error("Login DB error: " + ex.getMessage());
            }
        });
    }

    private void openMainFrame(User user) {
        dispose();                   // close login
        new MainFrame(user).setVisible(true);
    }
}
