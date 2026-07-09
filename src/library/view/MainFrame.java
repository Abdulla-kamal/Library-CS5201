package library.view;

import library.model.User;
import library.util.BackgroundTask;
import library.util.FileLogger;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window with a tabbed pane for each feature area.
 *
 * OOP demonstrated:
 *   - Composition: MainFrame "has-a" BookPanel, MemberPanel, etc.
 *   - Polymorphism: each panel is added identically as a JComponent.
 */
public class MainFrame extends JFrame {

    private final User currentUser;

    public MainFrame(User user) {
        super("Library Management System");
        this.currentUser = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(960, 640);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 500));

        initUI();

        // Log the session start (Sequential DB)
        FileLogger.log("Session started for " + user.describe());

        // Test DB connection in background (Concurrency)
        BackgroundTask.run(() -> {
            String err = library.config.DatabaseConfig.testConnection();
            if (err != null) {
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this,
                                "Database warning: " + err,
                                "Connection", JOptionPane.WARNING_MESSAGE));
            }
        });
    }

    private void initUI() {
        // ── Top bar ──────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 60, 114));
        topBar.setPreferredSize(new Dimension(0, 42));

        JLabel lblTitle = new JLabel("  Library Management System (CS5201)");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        topBar.add(lblTitle, BorderLayout.WEST);

        JLabel lblUser = new JLabel("Logged in: " + currentUser.describe() + "  ");
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblUser.setForeground(Color.LIGHT_GRAY);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> logout());

        JPanel sessionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        sessionPanel.setOpaque(false);
        sessionPanel.add(lblUser);
        sessionPanel.add(btnLogout);
        topBar.add(sessionPanel, BorderLayout.EAST);

        // ── Tabbed pane ──────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));

        tabs.addTab("Books",   new BookPanel());
        tabs.addTab("Members", new MemberPanel());
        tabs.addTab("Borrow / Return", new BorrowPanel());
        tabs.addTab("Reports", new ReportPanel());
        if (currentUser.isAdmin()) {
            tabs.addTab("Admin", new AdminPanel());
        }

        // ── Layout ───────────────────────────────────────────────
        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs,  BorderLayout.CENTER);
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Logout and return to the login screen?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        FileLogger.log("Session ended for " + currentUser.describe());
        dispose();
        new LoginFrame().setVisible(true);
    }
}
