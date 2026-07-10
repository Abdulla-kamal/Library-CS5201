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
        setSize(1180, 760);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(960, 620));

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
        topBar.setBackground(ModernTheme.SURFACE);
        topBar.setPreferredSize(new Dimension(0, 76));
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernTheme.BORDER),
                BorderFactory.createEmptyBorder(0, 24, 0, 20)));

        JLabel lblTitle = new JLabel("Libra");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(ModernTheme.TEXT);
        topBar.add(lblTitle, BorderLayout.WEST);

        JLabel lblUser = new JLabel(currentUser.getName() + "  ·  " + currentUser.getRole());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(ModernTheme.MUTED);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFocusPainted(false);
        ModernTheme.styleSecondary(btnLogout);
        btnLogout.addActionListener(e -> logout());

        JPanel sessionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 18));
        sessionPanel.setOpaque(false);
        sessionPanel.add(lblUser);
        sessionPanel.add(btnLogout);
        topBar.add(sessionPanel, BorderLayout.EAST);

        // ── Tabbed pane ──────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setTabPlacement(JTabbedPane.LEFT);
        tabs.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        tabs.setBorder(BorderFactory.createEmptyBorder(16, 20, 20, 20));
        tabs.putClientProperty("JTabbedPane.tabType", "card");
        tabs.putClientProperty("JTabbedPane.tabsPopupPolicy", "never");
        tabs.putClientProperty("JTabbedPane.scrollButtonsPolicy", "never");

        tabs.addTab("  Books",   new BookPanel());
        tabs.addTab("  Members", new MemberPanel());
        tabs.addTab("  Borrow / Return", new BorrowPanel());
        tabs.addTab("  Reports", new ReportPanel());
        if (currentUser.isAdmin()) {
            tabs.addTab("  Admin", new AdminPanel());
        }

        // ── Layout ───────────────────────────────────────────────
        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(tabs,  BorderLayout.CENTER);
        ModernTheme.polish(tabs);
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
