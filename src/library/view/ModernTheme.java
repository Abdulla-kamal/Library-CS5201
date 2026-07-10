package library.view;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

/** Presentation-only theme shared by all Swing screens. */
final class ModernTheme {
    static final Color PRIMARY = new Color(79, 70, 229);
    static final Color PRIMARY_DARK = new Color(55, 48, 163);
    static final Color BACKGROUND = new Color(244, 247, 251);
    static final Color SURFACE = Color.WHITE;
    static final Color TEXT = new Color(30, 41, 59);
    static final Color MUTED = new Color(100, 116, 139);
    static final Color BORDER = new Color(226, 232, 240);
    static final Color DANGER = new Color(220, 38, 38);

    private ModernTheme() { }

    static void install() {
        FlatLightLaf.setup();

        FontUIResource regular = new FontUIResource("Segoe UI", Font.PLAIN, 14);
        FontUIResource semibold = new FontUIResource("Segoe UI Semibold", Font.PLAIN, 14);
        UIDefaults d = UIManager.getDefaults();
        Enumeration<Object> keys = d.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (key.toString().endsWith(".font")) d.put(key, regular);
        }

        d.put("Component.arc", 12);
        d.put("Button.arc", 12);
        d.put("TextComponent.arc", 10);
        d.put("CheckBox.arc", 5);
        d.put("Component.focusWidth", 1);
        d.put("Component.innerFocusWidth", 0);
        d.put("Component.focusColor", new ColorUIResource(165, 180, 252));
        d.put("Component.borderColor", new ColorUIResource(BORDER));
        d.put("Component.disabledBorderColor", new ColorUIResource(241, 245, 249));
        d.put("Button.default.background", new ColorUIResource(PRIMARY));
        d.put("Button.default.foreground", new ColorUIResource(Color.WHITE));
        d.put("Button.default.focusedBackground", new ColorUIResource(PRIMARY_DARK));
        d.put("Button.margin", new Insets(8, 16, 8, 16));
        d.put("TextField.margin", new Insets(8, 12, 8, 12));
        d.put("Table.background", new ColorUIResource(SURFACE));
        d.put("Table.alternateRowColor", new ColorUIResource(248, 250, 252));
        d.put("Table.selectionBackground", new ColorUIResource(224, 231, 255));
        d.put("Table.selectionForeground", new ColorUIResource(TEXT));
        d.put("Table.gridColor", new ColorUIResource(BORDER));
        d.put("TableHeader.background", new ColorUIResource(241, 245, 249));
        d.put("TableHeader.foreground", new ColorUIResource(MUTED));
        d.put("TableHeader.font", semibold);
        d.put("TableHeader.height", 42);
        d.put("Table.rowHeight", 42);
        d.put("ScrollBar.width", 10);
        d.put("ScrollBar.thumbArc", 999);
        d.put("ScrollBar.trackArc", 999);
        d.put("TabbedPane.showTabSeparators", false);
        d.put("TabbedPane.showContentSeparator", false);
        d.put("TabbedPane.tabHeight", 48);
        d.put("TabbedPane.minimumTabWidth", 160);
        d.put("TabbedPane.selectedBackground", new ColorUIResource(238, 242, 255));
        d.put("TabbedPane.hoverColor", new ColorUIResource(241, 245, 249));
        d.put("TabbedPane.focusColor", new ColorUIResource(238, 242, 255));
        d.put("TabbedPane.underlineColor", new ColorUIResource(PRIMARY));
        d.put("OptionPane.background", new ColorUIResource(SURFACE));
        d.put("Panel.background", new ColorUIResource(BACKGROUND));
    }

    static Border cardBorder(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    static void stylePrimary(JButton button) {
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.putClientProperty("JButton.defaultButton", true);
    }

    static void styleSecondary(JButton button) {
        button.setBackground(SURFACE);
        button.setForeground(TEXT);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        button.putClientProperty("JButton.buttonType", "roundRect");
    }

    static void polish(Component component) {
        if (component instanceof JTable table) {
            table.setRowHeight(36);
            table.setShowVerticalLines(false);
            table.setIntercellSpacing(new Dimension(0, 1));
            table.getTableHeader().setPreferredSize(new Dimension(0, 38));
            table.getTableHeader().setReorderingAllowed(false);
            table.setSelectionBackground(new Color(224, 231, 255));
            table.setSelectionForeground(TEXT);
        } else if (component instanceof JScrollPane scroll) {
            scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
            scroll.getViewport().setBackground(SURFACE);
        } else if (component instanceof JTextField field) {
            field.setPreferredSize(new Dimension(field.getPreferredSize().width, 36));
            field.putClientProperty("JTextField.showClearButton", true);
        } else if (component instanceof JComboBox<?> combo) {
            combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 36));
        } else if (component instanceof JButton button) {
            styleSecondary(button);
            String text = button.getText().toLowerCase();
            if (text.equals("add") || text.startsWith("add ") || text.equals("borrow") ||
                    text.equals("login") || text.equals("update")) stylePrimary(button);
            if (text.equals("delete")) button.setForeground(DANGER);
        } else if (component instanceof JPanel panel && panel.getBorder() != null &&
                !(panel.getBorder() instanceof javax.swing.border.EmptyBorder)) {
            panel.setBackground(SURFACE);
        }

        if (component instanceof Container container) {
            for (Component child : container.getComponents()) polish(child);
        }
    }
}
