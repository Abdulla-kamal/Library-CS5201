package library.view;

import library.util.BackgroundTask;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point.
 *
 * Responsibilities:
 * 1. Set the system look and feel.
 * 2. Show the LoginFrame on the Event Dispatch Thread.
 * 3. Register a shutdown hook to stop the background thread pool.
 */
public class    Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // The default Swing look and feel is still usable.
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        Runtime.getRuntime().addShutdownHook(new Thread(BackgroundTask::shutdown));
    }
}
