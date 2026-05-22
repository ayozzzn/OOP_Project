package university.models.users;

import university.enums.Language;
import university.enums.UserRole;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Admin extends Employee {
    private static final long serialVersionUID = 1L;
    private final List<String> logFile;

    public Admin(String id, String firstName, String lastName, String password, Language language,
                 double salary, String department) {
        super(id, firstName, lastName, password, language, salary, department, UserRole.ADMIN);
        this.logFile = new ArrayList<>();
    }

    public void addUser(User user, List<User> userList) {
        userList.add(user);
        writeLog("Added user: " + user.getId());
    }

    public void removeUser(User user, List<User> userList) {
        userList.remove(user);
        writeLog("Removed user: " + user.getId());
    }

    public void writeLog(String entry) {
        logFile.add("[" + LocalDateTime.now() + "] " + entry);
    }

    public void viewLogs() {
        System.out.println("=== System Log ===");
        logFile.forEach(System.out::println);
    }

    @Override
    public void performDuties() {
        System.out.println("Admin " + getFullName() + " is managing system configuration.");
    }

    public List<String> getLogFile() { return Collections.unmodifiableList(logFile); }
    @Override
    public String getInfo() { return String.format("Admin{%s, logs=%d}", getFullName(), logFile.size()); }
}