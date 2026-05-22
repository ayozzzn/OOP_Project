package university.patterns.singleton;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Logger implements Serializable {
    private static final long serialVersionUID = 1L;

    private static Logger instance;

    private final List<String> logs;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Logger() {
        logs = new ArrayList<>();
    }

    public static Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }

    public static void setInstance(Logger logger) {
        instance = logger;
    }

    public void log(String userId, String action) {
        String entry = String.format("[%s] USER[%s]: %s", LocalDateTime.now().format(FMT), userId, action);
        logs.add(entry);
        System.out.println("[LOG] " + entry);
    }

    public void log(String action) {
        String entry = String.format("[%s] SYSTEM: %s", LocalDateTime.now().format(FMT), action);
        logs.add(entry);
    }

    public void printAll() {
        System.out.println("=== System Logs (" + logs.size() + " entries) ===");
        logs.forEach(System.out::println);
    }

    public List<String> getLogs() {
        return Collections.unmodifiableList(logs);
    }

    public List<String> getLogsByUser(String userId) {
        return logs.stream()
                .filter(l -> l.contains("USER[" + userId + "]"))
                .collect(java.util.stream.Collectors.toList());
    }

    public void clear() {
        logs.clear();
    }

    @Override
    public String toString() {
        return "Logger{entries=" + logs.size() + "}";
    }
}