package university.ui;

import university.db.DatabaseManager;
import university.enums.*;
import university.models.courses.Course;
import university.models.users.*;
import university.patterns.decorator.UserFactory;
import university.patterns.singleton.Database;
import university.patterns.singleton.Logger;
import university.services.*;
import java.util.List;

public class AdminMenu extends BaseMenu {

    private final Admin admin;
    private final ReportService rs = ReportService.getInstance();
    private final MessageService ms = MessageService.getInstance();
    private final SearchService search = SearchService.getInstance();
    private final ResearchService resSvc = ResearchService.getInstance();
    private final AuthService auth = AuthService.getInstance();
    private final DatabaseManager dbMgr = DatabaseManager.getInstance();

    public AdminMenu(Admin admin) {
        this.admin = admin;
    }

    @Override
    public void show() {
        while (true) {
            printHeader("ADMIN  —  " + admin.getFullName());
            printOption(1, "List all users");
            printOption(2, "Add user");
            printOption(3, "Remove user");
            printOption(4, "Reset user password");
            printSeparator();
            printOption(5, "All courses");
            printOption(6, "Toggle course approval");
            printSeparator();
            printOption(7, "University summary");
            printOption(8, "Students by GPA");
            printOption(9, "Teachers by rating");
            printOption(10, "Top cited researchers");
            printSeparator();
            printOption(11, "Search users by name");
            printOption(12, "Search courses by name");
            printSeparator();
            printOption(13, "View system logs");
            printOption(14, "Save data to disk");
            printOption(15, "Load data from disk");
            printOption(16, "Reset all data  ⚠");
            printSeparator();
            printOption(17, "Send message");
            printOption(18, "Inbox");
            printOption(0, "Logout");
            printSeparator();

            switch (readChoice(0, 18)) {
                case 1 -> listAllUsers();
                case 2 -> addUser();
                case 3 -> removeUser();
                case 4 -> resetPassword();
                case 5 -> viewCourses();
                case 6 -> toggleCourseApproval();
                case 7 -> {
                    rs.printUniversitySummary();
                    pause();
                }
                case 8 -> {
                    rs.printAllStudentsSortedByGpa();
                    pause();
                }
                case 9 -> {
                    rs.printTeachersSortedByRating();
                    pause();
                }
                case 10 -> {
                    resSvc.printTopCitedResearchers();
                    pause();
                }
                case 11 -> {
                    search.findUsersByName(readString("Name regex"));
                    pause();
                }
                case 12 -> {
                    search.findCoursesByName(readString("Course regex"));
                    pause();
                }
                case 13 -> viewLogs();
                case 14 -> {
                    dbMgr.saveAll();
                    pause();
                }
                case 15 -> {
                    dbMgr.loadAll();
                    pause();
                }
                case 16 -> resetData();
                case 17 -> sendMessage();
                case 18 -> viewInbox();
                case 0 -> {
                    auth.logout();
                    return;
                }
            }
        }
    }

    private void listAllUsers() {
        printHeader("ALL USERS");
        Database.getInstance().getUsers().forEach(u ->
                System.out.printf("  %-15s %-30s %s%n",
                        "[" + u.getRole() + "]", u.getFullName(), u.getLogin()));
        pause();
    }

    private void addUser() {
        printHeader("ADD USER");
        printOption(1, "Student");
        printOption(2, "Graduate Student");
        printOption(3, "Teacher");
        printOption(4, "Manager");
        printOption(5, "Tech Support");

        int type = readChoice(1, 5);
        String first = readString("First name");
        String last = readString("Last name");
        String pass = readString("Password");

        printOption(1, "EN");
        printOption(2, "RU");
        printOption(3, "KZ");
        Language lang = switch (readChoice(1, 3)) {
            case 2 -> Language.RU;
            case 3 -> Language.KZ;
            default -> Language.EN;
        };

        User user = switch (type) {
            case 1 -> {
                int year = (int) readDouble("Year of study", 1, 4);
                String major = readString("Major");
                yield UserFactory.createStudent(first, last, pass, lang, year, major);
            }
            case 2 -> {
                int year = (int) readDouble("Year of study", 1, 4);
                String major = readString("Major");
                printOption(1, "MASTER");
                printOption(2, "PHD");
                DegreeType deg = readChoice(1, 2) == 1 ? DegreeType.MASTER : DegreeType.PHD;
                yield UserFactory.createGraduateStudent(first, last, pass, lang, year, major, deg);
            }
            case 3 -> {
                double salary = readDouble("Salary", 0, 2000000);
                String dept = readString("Department");
                printOption(1, "PROFESSOR");
                printOption(2, "SENIOR_LECTOR");
                printOption(3, "LECTOR");
                printOption(4, "TUTOR");
                TeacherPosition pos = switch (readChoice(1, 4)) {
                    case 2 -> TeacherPosition.SENIOR_LECTOR;
                    case 3 -> TeacherPosition.LECTOR;
                    case 4 -> TeacherPosition.TUTOR;
                    default -> TeacherPosition.PROFESSOR;
                };
                yield UserFactory.createTeacher(first, last, pass, lang, salary, dept, pos);
            }
            case 4 -> {
                double salary = readDouble("Salary", 0, 2000000);
                String dept = readString("Department");
                printOption(1, "OR (Registrar)");
                printOption(2, "DEPARTMENT");
                printOption(3, "DEAN");
                ManagerType mgrType = switch (readChoice(1, 3)) {
                    case 2 -> ManagerType.DEPARTMENT;
                    case 3 -> ManagerType.DEAN;
                    default -> ManagerType.OR;
                };
                yield UserFactory.createManager(first, last, pass, lang, salary, dept, mgrType);
            }
            default -> {
                double salary = readDouble("Salary", 0, 2000000);
                String dept = readString("Department");
                yield UserFactory.createTechSupport(first, last, pass, lang, salary, dept);
            }
        };

        Database.getInstance().addUser(user);
        printSuccess("User created: login=" + user.getLogin() + "  password=" + pass);
        pause();
    }

    private void removeUser() {
        printHeader("REMOVE USER");
        String login = readString("Login of user to remove");
        var user = Database.getInstance().findUserByLogin(login);
        if (user == null) {
            printError("User not found.");
            pause();
            return;
        }
        if (readYesNo("Remove " + user.getFullName() + "?")) {
            Database.getInstance().removeUser(user);
            printSuccess("User removed.");
        }
        pause();
    }

    private void resetPassword() {
        printHeader("RESET PASSWORD");
        String login = readString("User login");
        var user = Database.getInstance().findUserByLogin(login);
        if (user == null) {
            printError("User not found.");
            pause();
            return;
        }
        String newPass = readString("New password");
        user.setPassword(newPass);
        printSuccess("Password reset for " + user.getFullName());
        pause();
    }

    private void viewCourses() {
        printHeader("ALL COURSES");
        Database.getInstance().getCourses().forEach(c ->
                System.out.printf("  %-40s [%s]%n", c.getName(),
                        c.isApproved() ? "APPROVED" : "PENDING"));
        pause();
    }

    private void toggleCourseApproval() {
        printHeader("TOGGLE COURSE APPROVAL");
        List<Course> courses = Database.getInstance().getCourses();
        if (courses.isEmpty()) {
            printInfo("No courses.");
            pause();
            return;
        }
        for (int i = 0; i < courses.size(); i++)
            System.out.printf("  [%d] %-40s [%s]%n", i + 1,
                    courses.get(i).getName(), courses.get(i).isApproved() ? "✔" : "✘");
        int idx = readChoice(1, courses.size()) - 1;
        Course c = courses.get(idx);
        c.setApproved(!c.isApproved());
        printSuccess(c.getName() + " is now " + (c.isApproved() ? "APPROVED" : "PENDING"));
        pause();
    }

    private void viewLogs() {
        printHeader("SYSTEM LOGS");
        admin.viewLogs();
        Logger.getInstance().printAll();
        pause();
    }

    private void resetData() {
        printHeader("RESET ALL DATA");
        printError("This will PERMANENTLY delete all saved data!");
        if (readYesNo("Are you sure?")) {
            dbMgr.resetAll();
            printSuccess("All data has been reset.");
        } else {
            printInfo("Reset cancelled.");
        }
        pause();
    }

    private void sendMessage() {
        printHeader("SEND MESSAGE");
        String login = readString("Receiver login");
        var receiver = Database.getInstance().findUserByLogin(login);
        if (receiver == null) {
            printError("User not found.");
            pause();
            return;
        }
        String content = readString("Message");
        ms.sendMessage(admin, receiver, content);
        printSuccess("Message sent.");
        pause();
    }

    private void viewInbox() {
        printHeader("INBOX");
        ms.printInbox(admin);
        pause();
    }
}