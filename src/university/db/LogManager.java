package university.db;

import university.patterns.singleton.Logger;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class LogManager {

    private static final int PAGE_SIZE = 20;
    private static LogManager instance;

    private LogManager() {}

    public static LogManager getInstance() {
        if (instance == null) instance = new LogManager();
        return instance;
    }

    public void printRecent(int n) {
        List<String> logs = Logger.getInstance().getLogs();
        int from = Math.max(0, logs.size() - n);
        System.out.printf("=== Last %d Log Entries ===%n", n);
        logs.subList(from, logs.size()).forEach(System.out::println);
    }

    public void printPage(int page) {
        List<String> logs = Logger.getInstance().getLogs();
        int from = page * PAGE_SIZE;
        if (from >= logs.size()) {
            System.out.println("No entries on page " + page + ".");
            return;
        }
        int to = Math.min(from + PAGE_SIZE, logs.size());
        System.out.printf("=== Log Page %d (%d – %d of %d) ===%n",
                page, from + 1, to, logs.size());
        logs.subList(from, to).forEach(System.out::println);
    }

    public void printForUser(String userId) {
        List<String> entries = Logger.getInstance().getLogsByUser(userId);
        System.out.printf("=== Logs for USER[%s] (%d entries) ===%n", userId, entries.size());
        entries.forEach(System.out::println);
    }

    public List<String> filterByKeyword(String keyword) {
        String lower = keyword.toLowerCase();
        return Logger.getInstance().getLogs().stream()
                .filter(l -> l.toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<String> filterByDate(LocalDate date) {
        String prefix = date.toString();
        return Logger.getInstance().getLogs().stream()
                .filter(l -> l.contains(prefix))
                .collect(Collectors.toList());
    }

    public List<String> getErrors() {
        return Logger.getInstance().getLogs().stream()
                .filter(l -> l.toUpperCase().contains("ERROR"))
                .collect(Collectors.toList());
    }

    public int totalEntries() {
        return Logger.getInstance().getLogs().size();
    }

    public void printSummary() {
        List<String> logs = Logger.getInstance().getLogs();
        long errors = logs.stream().filter(l -> l.toUpperCase().contains("ERROR")).count();
        System.out.println("=== Log Summary ===");
        System.out.printf("  Total entries : %d%n", logs.size());
        System.out.printf("  Error entries : %d%n", errors);
    }

    public void exportToFile(String filePath) {
        List<String> logs = Logger.getInstance().getLogs();
        try (FileWriter fw = new FileWriter(filePath)) {
            for (String entry : logs) {
                fw.write(entry);
                fw.write(System.lineSeparator());
            }
            System.out.println("[LogManager] Exported " + logs.size() + " entries to " + filePath);
        } catch (IOException e) {
            System.err.println("[LogManager] Export failed: " + e.getMessage());
        }
    }

    public void clearLogs() {
        Logger.getInstance().clear();
        System.out.println("[LogManager] Logs cleared.");
    }
}