package university.ui;

import university.communication.News;
import university.enums.CourseType;
import university.models.courses.Course;
import university.models.users.Manager;
import university.models.users.Student;
import university.models.users.Teacher;
import university.patterns.singleton.Database;
import university.services.*;
import java.util.List;

public class ManagerMenu extends BaseMenu {

    private final Manager manager;
    private final CourseService cs = CourseService.getInstance();
    private final ReportService rs = ReportService.getInstance();
    private final MessageService ms = MessageService.getInstance();
    private final SearchService search = SearchService.getInstance();
    private final AuthService auth = AuthService.getInstance();

    public ManagerMenu(Manager manager) {
        this.manager = manager;
    }

    @Override
    public void show() {
        while (true) {
            printHeader("MANAGER  —  " + manager.getFullName() + "  [" + manager.getManagerType() + "]");
            printOption(1, "All courses");
            printOption(2, "Approve a course");
            printOption(3, "Add new course");
            printOption(4, "Assign teacher to course");
            printSeparator();
            printOption(5, "All students (by GPA)");
            printOption(6, "All students (alphabetical)");
            printOption(7, "Academic report");
            printOption(8, "Teacher report");
            printOption(9, "University summary");
            printSeparator();
            printOption(10, "Manage news");
            printOption(11, "Search students by major");
            printOption(12, "Search courses by name");
            printOption(13, "View student details");
            printSeparator();
            printOption(14, "Send message");
            printOption(15, "Inbox");
            printOption(0, "Logout");
            printSeparator();

            switch (readChoice(0, 15)) {
                case 1 -> viewAllCourses();
                case 2 -> approveCourse();
                case 3 -> addCourse();
                case 4 -> assignTeacher();
                case 5 -> {
                    rs.printAllStudentsSortedByGpa();
                    pause();
                }
                case 6 -> {
                    rs.printAllStudentsAlphabetically();
                    pause();
                }
                case 7 -> academicReport();
                case 8 -> teacherReport();
                case 9 -> {
                    rs.printUniversitySummary();
                    pause();
                }
                case 10 -> manageNews();
                case 11 -> {
                    search.findStudentsByMajor(readString("Major regex"));
                    pause();
                }
                case 12 -> {
                    search.findCoursesByName(readString("Course name regex"));
                    pause();
                }
                case 13 -> viewStudentDetails();
                case 14 -> sendMessage();
                case 15 -> viewInbox();
                case 0 -> {
                    auth.logout();
                    return;
                }
            }
        }
    }

    private void viewAllCourses() {
        printHeader("ALL COURSES");
        List<Course> courses = cs.getApprovedCourses();
        if (courses.isEmpty()) {
            printInfo("No approved courses.");
            pause();
            return;
        }
        courses.forEach(c -> cs.printCourseInfo(c));
        pause();
    }

    private void approveCourse() {
        printHeader("APPROVE COURSE");
        List<Course> pending = Database.getInstance().getCourses().stream()
                .filter(c -> !c.isApproved()).toList();
        if (pending.isEmpty()) {
            printInfo("No pending courses.");
            pause();
            return;
        }
        for (int i = 0; i < pending.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, pending.get(i).getName());
        int idx = readChoice(1, pending.size()) - 1;
        manager.approveCourse(pending.get(idx));
        pause();
    }

    private void addCourse() {
        printHeader("ADD NEW COURSE");
        String name = readString("Course name");
        String code = readString("Course code (e.g. CS301)");
        int credits = (int) readDouble("Credits", 1, 10);
        String major = readString("For major (e.g. CS)");
        int year = (int) readDouble("For year", 1, 4);
        int maxStu = (int) readDouble("Max students", 1, 200);

        printOption(1, "MAJOR");
        printOption(2, "MINOR");
        printOption(3, "FREE_ELECTIVE");
        CourseType type = switch (readChoice(1, 3)) {
            case 2 -> CourseType.MINOR;
            case 3 -> CourseType.FREE_ELECTIVE;
            default -> CourseType.MAJOR;
        };

        Course course = new Course(name, code, credits, type, maxStu, year, major);
        cs.addCourse(course);
        printSuccess("Course added (pending approval).");
        pause();
    }

    private void assignTeacher() {
        printHeader("ASSIGN TEACHER TO COURSE");
        List<Teacher> teachers = Database.getInstance().getTeachers();
        List<Course> courses = cs.getApprovedCourses();
        if (teachers.isEmpty() || courses.isEmpty()) {
            printError("Need at least one teacher and one approved course.");
            pause();
            return;
        }
        for (int i = 0; i < teachers.size(); i++)
            System.out.printf("  [%d] %s (%s)%n", i + 1,
                    teachers.get(i).getFullName(), teachers.get(i).getPosition());
        int tIdx = readChoice(1, teachers.size()) - 1;

        for (int i = 0; i < courses.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, courses.get(i).getName());
        int cIdx = readChoice(1, courses.size()) - 1;

        manager.assignCourse(teachers.get(tIdx), courses.get(cIdx));
        pause();
    }

    private void academicReport() {
        printHeader("ACADEMIC REPORT");
        manager.createAcademicReport(Database.getInstance().getStudents());
        pause();
    }

    private void teacherReport() {
        printHeader("TEACHER REPORT");
        List<Teacher> teachers = Database.getInstance().getTeachers();
        if (teachers.isEmpty()) {
            printInfo("No teachers.");
            pause();
            return;
        }
        for (int i = 0; i < teachers.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, teachers.get(i).getFullName());
        int idx = readChoice(1, teachers.size()) - 1;
        rs.printTeacherReport(teachers.get(idx));
        pause();
    }

    private void viewStudentDetails() {
        printHeader("VIEW STUDENT DETAILS");
        String login = readString("Student login");
        Student student = Database.getInstance().getStudents().stream()
                .filter(s -> s.getLogin().equalsIgnoreCase(login))
                .findFirst().orElse(null);
        if (student == null) {
            printError("Student not found.");
            pause();
            return;
        }
        System.out.println("=== Student Information ===");
        System.out.println("  Name      : " + student.getFullName());
        System.out.println("  ID        : " + student.getId());
        System.out.println("  Major     : " + student.getMajor());
        System.out.println("  Year      : " + student.getYearOfStudy());
        System.out.println("  GPA       : " + String.format("%.2f", student.getGpa()));
        System.out.println("  Credits   : " + student.getTotalCredits() + " / " + Student.MAX_CREDITS);
        System.out.println("  Fail count: " + student.getFailCount());
        System.out.println("\n=== Enrolled Courses ===");
        if (student.getCourses().isEmpty()) {
            System.out.println("  No courses enrolled.");
        } else {
            student.getCourses().forEach(c -> System.out.println("  - " + c.getName()));
        }
        pause();
    }

    private void manageNews() {
        printHeader("MANAGE NEWS");
        printOption(1, "View all news");
        printOption(2, "Post news announcement");
        printOption(0, "Back");
        int choice = readChoice(0, 2);
        switch (choice) {
            case 1 -> {
                System.out.println("=== University News ===");
                List<News> newsList = Database.getInstance().getNewsList();
                if (newsList.isEmpty()) {
                    printInfo("No news.");
                } else {
                    newsList.forEach(n -> System.out.println("  " + n));
                }
                pause();
            }
            case 2 -> {
                String title = readString("News title");
                String content = readString("Content");
                String topic = readString("Topic (e.g. General / Research / Events)");
                News news = new News(title, content, topic, manager);
                Database.getInstance().addNews(news);
                printSuccess("News posted: " + title);
                pause();
            }
            default -> {
            }
        }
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
        ms.sendMessage(manager, receiver, content);
        printSuccess("Message sent.");
        pause();
    }

    private void viewInbox() {
        printHeader("INBOX");
        ms.printInbox(manager);
        pause();
    }
}