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
        super("Libra | Secure sign in");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1040, 640);
        setLocationRelativeTo(null);
        setResizable(false);

        // Pre-fill from cache
        String lastUser = prefs.get("lastUsername");
        if (lastUser != null) txtUser.setText(lastUser);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildBrandPanel());
        root.add(buildSignInPanel());
        setContentPane(root);

        // Enter key triggers login
        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> attemptLogin());
        ModernTheme.stylePrimary(btnLogin);
    }

    private JPanel buildBrandPanel() {
        JPanel brand = new GradientPanel();
        brand.setOpaque(false);
        brand.setLayout(new GridBagLayout());
        brand.setBorder(BorderFactory.createEmptyBorder(60, 58, 50, 58));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("LIBRA");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel("<html>Your library,<br>beautifully organized.</html>");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 38));
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel copy = new JLabel("<html>A focused workspace for books, members,<br>loans, and reporting.</html>");
        copy.setForeground(new Color(224, 231, 255));
        copy.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        copy.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(logo);
        content.add(Box.createVerticalStrut(88));
        content.add(heading);
        content.add(Box.createVerticalStrut(22));
        content.add(copy);
        content.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("LIBRARY MANAGEMENT  /  CS5201");
        footer.setForeground(new Color(199, 210, 254));
        footer.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 11));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(Box.createVerticalStrut(100));
        content.add(footer);
        brand.add(content);
        return brand;
    }

    private JPanel buildSignInPanel() {
        JPanel side = new JPanel(new GridBagLayout());
        side.setBackground(new Color(248, 250, 252));
        side.setBorder(BorderFactory.createEmptyBorder(46, 58, 46, 58));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(390, 470));

        JLabel eyebrow = new JLabel("SECURE ACCESS");
        eyebrow.setForeground(ModernTheme.PRIMARY);
        eyebrow.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 12));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Welcome back");
        title.setForeground(ModernTheme.TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Enter your details to continue to the dashboard.");
        subtitle.setForeground(ModernTheme.MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLabel = fieldLabel("Username");
        JLabel passLabel = fieldLabel("Password");
        styleLoginField(txtUser);
        styleLoginField(txtPass);
        txtUser.setToolTipText("Enter your library username");
        txtPass.setToolTipText("Enter your account password");

        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);
        showPassword.setForeground(ModernTheme.MUTED);
        showPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        char passwordEcho = txtPass.getEchoChar();
        showPassword.addActionListener(e ->
                txtPass.setEchoChar(showPassword.isSelected() ? (char) 0 : passwordEcho));

        lblStatus.setForeground(ModernTheme.DANGER);
        lblStatus.setHorizontalAlignment(SwingConstants.LEFT);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        btnLogin.setText("Sign in to dashboard");
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setPreferredSize(new Dimension(390, 44));

        form.add(eyebrow);
        form.add(Box.createVerticalStrut(12));
        form.add(title);
        form.add(Box.createVerticalStrut(10));
        form.add(subtitle);
        form.add(Box.createVerticalStrut(38));
        form.add(userLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(txtUser);
        form.add(Box.createVerticalStrut(20));
        form.add(passLabel);
        form.add(Box.createVerticalStrut(8));
        form.add(txtPass);
        form.add(Box.createVerticalStrut(8));
        form.add(showPassword);
        form.add(Box.createVerticalStrut(13));
        form.add(lblStatus);
        form.add(Box.createVerticalStrut(8));
        form.add(btnLogin);

        side.add(form);
        return side;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(ModernTheme.TEXT);
        label.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleLoginField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setForeground(ModernTheme.TEXT);
        field.setBackground(Color.WHITE);
        field.setCaretColor(ModernTheme.PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
                BorderFactory.createEmptyBorder(10, 13, 10, 13)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setPreferredSize(new Dimension(390, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private static final class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setPaint(new GradientPaint(0, 0, new Color(30, 27, 75),
                    getWidth(), getHeight(), ModernTheme.PRIMARY_DARK));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(new Color(255, 255, 255, 14));
            g.fillOval(getWidth() - 190, -80, 330, 330);
            g.fillOval(-150, getHeight() - 170, 330, 330);
            g.dispose();
            super.paintComponent(graphics);
        }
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
