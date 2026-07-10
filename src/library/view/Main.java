package library.view;

import library.util.BackgroundTask;

import javax.swing.SwingUtilities;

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
        ModernTheme.install();

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        Runtime.getRuntime().addShutdownHook(new Thread(BackgroundTask::shutdown));
    }
}
