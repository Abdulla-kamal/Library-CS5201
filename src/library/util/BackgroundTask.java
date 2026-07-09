package library.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Centralised background-work executor (the "Concurrency Utilities" requirement).
 *
 * Instead of spawning raw {@code new Thread()} calls everywhere, the whole
 * application uses this single two-thread pool with daemon threads so it
 * never blocks JVM shutdown. Swing callbacks (which run on the EDT) call
 * {@link #run(Runnable, Runnable)} to offload blocking work and then get
 * the "after" callback back on the EDT via SwingUtilities.invokeLater.
 */
public final class BackgroundTask {

    private static final ExecutorService POOL = Executors.newFixedThreadPool(2, new DaemonFactory());

    private BackgroundTask() { }

    /**
     * Run {@code background} off the EDT, then run {@code onDone} on the EDT.
     * Any exception thrown by the background task is printed to stderr and
     * swallowed so the UI never freezes.
     */
    public static void run(Runnable background, Runnable onDone) {
        POOL.submit(() -> {
            try {
                background.run();
            } catch (RuntimeException ex) {
                System.err.println("[BackgroundTask] " + ex.getMessage());
                ex.printStackTrace();
            } finally {
                if (onDone != null)
                    javax.swing.SwingUtilities.invokeLater(onDone);
            }
        });
    }

    /** Submit a fire-and-forget background task with no EDT follow-up. */
    public static void run(Runnable background) {
        run(background, null);
    }

    /** Shuts the pool down gracefully. Called when the application exits. */
    public static void shutdown() {
        POOL.shutdown();
        try {
            if (!POOL.awaitTermination(2, TimeUnit.SECONDS)) POOL.shutdownNow();
        } catch (InterruptedException e) {
            POOL.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /** ThreadFactory that produces low-priority daemon threads. */
    private static final class DaemonFactory implements ThreadFactory {
        private final AtomicInteger counter = new AtomicInteger();

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "library-bg-" + counter.incrementAndGet());
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        }
    }
}
