package com.stocktrading.cli;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Interactive CLI selector supporting live-refreshing rows with Up/Down arrow keys
 * in real terminals (macOS/Linux TTY), with automatic numbered-list fallback when
 * running in non-TTY consoles (such as IDE Run panes).
 */
public final class LiveStockSelector {

    private static final String ESC = "\033";
    private static final String CLEAR_SCREEN = ESC + "[H" + ESC + "[2J" + ESC + "[3J";
    private static final String HIDE_CURSOR = ESC + "[?25l";
    private static final String SHOW_CURSOR = ESC + "[?25h";
    private static final String RESET = ESC + "[0m";
    private static final String BOLD = ESC + "[1m";
    private static final String CYAN = ESC + "[36m";
    private static final String DIM = ESC + "[2m";

    private LiveStockSelector() {
    }

    public static void clearScreen() {
        System.out.print(CLEAR_SCREEN);
        System.out.flush();
    }

    /**
     * Displays an interactive menu whose rows are refreshed continuously from {@code rowSupplier}.
     *
     * @param title       heading shown above the list
     * @param rowSupplier returns the latest display lines (called repeatedly while waiting for input)
     * @param scanner     shared scanner used only in non-TTY fallback mode
     * @return 0-based selected index, or {@code -1} if cancelled or empty
     */
    public static int select(String title, Supplier<List<String>> rowSupplier, Scanner scanner) {
        List<String> initialRows = rowSupplier.get();
        if (initialRows.isEmpty()) {
            return -1;
        }

        String savedStty = getSttyState();
        if (savedStty != null) {
            return selectInteractiveTty(title, rowSupplier, savedStty, initialRows.size());
        }

        return selectFallbackNumbered(title, rowSupplier, scanner);
    }

    /**
     * Continuously clears the screen and renders the frame returned by {@code frameSupplier}
     * until the user presses any key (in TTY mode) or Enter (in non-TTY fallback mode).
     */
    public static void displayLive(Supplier<String> frameSupplier, Scanner scanner) {
        String savedStty = getSttyState();
        if (savedStty != null) {
            boolean rawEnabled = false;
            try (InputStream ttyIn = new FileInputStream("/dev/tty")) {
                runStty("-icanon", "-echo", "min", "0", "time", "1");
                rawEnabled = true;

                System.out.print(HIDE_CURSOR);
                System.out.flush();

                long lastRenderTime = 0L;
                while (true) {
                    long now = System.currentTimeMillis();
                    if (now - lastRenderTime >= 500) {
                        System.out.print(CLEAR_SCREEN + frameSupplier.get());
                        System.out.flush();
                        lastRenderTime = now;
                    }

                    int ch = ttyIn.read();
                    if (ch != -1) {
                        return;
                    }
                }
            } catch (IOException ignored) {
                return;
            } finally {
                System.out.print(SHOW_CURSOR + RESET);
                System.out.flush();
                if (rawEnabled) {
                    try {
                        runStty(savedStty);
                    } catch (IOException ignored) {
                        // Best-effort restore
                    }
                }
                System.out.println();
            }
        }

        // Non-TTY fallback: refresh every 1s until user presses Enter
        ScheduledExecutorService refresher = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "LiveViewFallbackRefresher");
            t.setDaemon(true);
            return t;
        });
        try {
            refresher.scheduleAtFixedRate(() -> {
                System.out.print(CLEAR_SCREEN + frameSupplier.get());
                System.out.flush();
            }, 0, 1, TimeUnit.SECONDS);

            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
        } finally {
            refresher.shutdownNow();
        }
    }

    private static int selectInteractiveTty(
            String title,
            Supplier<List<String>> rowSupplier,
            String savedStty,
            int initialCount
    ) {
        int selected = 0;
        int renderedLines = 0;
        boolean rawEnabled = false;

        try (InputStream ttyIn = new FileInputStream("/dev/tty")) {
            // Non-canonical, no echo, read timeout 100ms (time=1 decisecond)
            runStty("-icanon", "-echo", "min", "0", "time", "1");
            rawEnabled = true;

            System.out.print(HIDE_CURSOR);
            System.out.flush();

            long lastRenderTime = 0L;
            List<String> rows = rowSupplier.get();

            while (true) {
                long now = System.currentTimeMillis();
                if (now - lastRenderTime >= 500 || renderedLines == 0) {
                    rows = rowSupplier.get();
                    if (rows.isEmpty()) {
                        return -1;
                    }
                    if (selected >= rows.size()) {
                        selected = rows.size() - 1;
                    }
                    renderedLines = render(title, rows, selected, renderedLines);
                    lastRenderTime = now;
                }

                int ch = ttyIn.read();
                if (ch == -1) {
                    continue;
                }

                if (ch == '\r' || ch == '\n') {
                    return selected;
                }

                if (ch == 'q' || ch == 'Q') {
                    return -1;
                }

                if (ch == 27) { // ESC or escape sequence (arrow keys)
                    int next = ttyIn.read();
                    if (next == -1) {
                        // Bare ESC cancels
                        return -1;
                    }
                    if (next == '[') {
                        int arrow = ttyIn.read();
                        if (arrow == 'A') { // Up arrow
                            selected = (selected - 1 + rows.size()) % rows.size();
                            renderedLines = render(title, rows, selected, renderedLines);
                        } else if (arrow == 'B') { // Down arrow
                            selected = (selected + 1) % rows.size();
                            renderedLines = render(title, rows, selected, renderedLines);
                        }
                    }
                }
            }
        } catch (IOException ex) {
            return -1;
        } finally {
            System.out.print(SHOW_CURSOR + RESET);
            System.out.flush();
            if (rawEnabled) {
                try {
                    runStty(savedStty);
                } catch (IOException ignored) {
                    // Best-effort restore
                }
            }
            // Clear a newline after leaving interactive menu
            System.out.println();
        }
    }

    private static int render(String title, List<String> rows, int selected, int previousLines) {
        StringBuilder sb = new StringBuilder();
        sb.append(CLEAR_SCREEN);

        int lines = 0;

        sb.append(BOLD).append(title).append(RESET).append("\n");
        lines++;

        sb.append(DIM).append("Use ↑/↓ arrows to move, Enter to select, q/Esc to cancel (live prices)")
                .append(RESET).append("\n");
        lines++;

        sb.append("--------------------------------------------------------------------\n");
        lines++;

        for (int i = 0; i < rows.size(); i++) {
            if (i == selected) {
                sb.append(CYAN).append(BOLD).append("❯ ").append(rows.get(i)).append(RESET);
            } else {
                sb.append("  ").append(rows.get(i));
            }
            sb.append("\n");
            lines++;
        }

        sb.append("--------------------------------------------------------------------\n");
        lines++;

        System.out.print(sb);
        System.out.flush();
        return lines;
    }

    private static int selectFallbackNumbered(String title, Supplier<List<String>> rowSupplier, Scanner scanner) {
        ScheduledExecutorService refresher = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "LiveStockFallbackRefresher");
            t.setDaemon(true);
            return t;
        });

        Runnable printLiveScreen = () -> {
            List<String> rows = rowSupplier.get();
            StringBuilder sb = new StringBuilder();
            // Clear screen, move cursor to top-left, and print static frame
            sb.append(CLEAR_SCREEN);
            sb.append(title).append("\n");
            sb.append("(Live prices - refreshing every 1s | Type a number and press Enter)\n");
            sb.append("--------------------------------------------------------------------\n");
            for (int i = 0; i < rows.size(); i++) {
                sb.append(String.format("  %d. %s%n", i + 1, rows.get(i)));
            }
            sb.append("--------------------------------------------------------------------\n");
            sb.append("  0. Cancel\n");
            sb.append("Enter selection (0-").append(rows.size()).append("): ");
            System.out.print(sb);
            System.out.flush();
        };

        try {
            // Print immediately, then refresh every 1 second
            refresher.scheduleAtFixedRate(printLiveScreen, 0, 1, TimeUnit.SECONDS);

            while (true) {
                if (!scanner.hasNextLine()) {
                    return -1;
                }
                String input = scanner.nextLine().trim();
                int size = rowSupplier.get().size();
                try {
                    int choice = Integer.parseInt(input);
                    if (choice == 0) {
                        return -1;
                    }
                    if (choice >= 1 && choice <= size) {
                        return choice - 1;
                    }
                    System.out.println("Please enter a number between 0 and " + size + ".");
                } catch (NumberFormatException ex) {
                    System.out.println("Invalid input. Please enter a valid number.");
                }
            }
        } finally {
            refresher.shutdownNow();
        }
    }

    private static String getSttyState() {
        try {
            Process process = new ProcessBuilder("sh", "-c", "stty -g < /dev/tty")
                    .redirectErrorStream(true)
                    .start();
            String state = new String(process.getInputStream().readAllBytes()).trim();
            int exit = process.waitFor();
            return (exit == 0 && !state.isEmpty()) ? state : null;
        } catch (IOException | InterruptedException ex) {
            if (ex instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return null;
        }
    }

    private static void runStty(String... args) throws IOException {
        StringBuilder cmd = new StringBuilder("stty");
        for (String arg : args) {
            cmd.append(' ').append(arg);
        }
        cmd.append(" < /dev/tty");

        Process process = new ProcessBuilder("sh", "-c", cmd.toString()).start();
        try {
            process.waitFor();
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
