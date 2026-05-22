package university.ui;

import university.models.courses.Course;
import university.models.users.Student;
import university.models.users.Teacher;
import university.services.*;
import university.exceptions.*;
import java.util.List;

public class StudentMenu extends BaseMenu {

    protected final Student student;
    protected final CourseService cs = CourseService.getInstance();
    protected final ReportService rs = ReportService.getInstance();
    protected final MessageService ms = MessageService.getInstance();
    protected final AuthService auth = AuthService.getInstance();

    public StudentMenu(Student student) {
        this.student = student;
    }

    @Override
    public void show() {
        while (true) {
            printHeader("STUDENT  —  " + student.getFullName());
            printOption(1, "View available courses");
            printOption(2, "Register for a course");
            printOption(3, "Drop a course");
            printOption(4, "My courses & marks");
            printOption(5, "View transcript");
            printOption(6, "Rate a teacher");
            printOption(7, "Send message");
            printOption(8, "Inbox");
            printOption(9, "Notifications");
            printOption(0, "Logout");
            printSeparator();

            switch (readChoice(0, 9)) {
                case 1 -> viewAvailableCourses();
                case 2 -> registerCourse();
                case 3 -> dropCourse();
                case 4 -> viewMyCoursesAndMarks();
                case 5 -> viewTranscript();
                case 6 -> rateTeacher();
                case 7 -> sendMessage();
                case 8 -> viewInboxStudent();
                case 9 -> viewNotifications();
                case 0 -> {
                    auth.logout();
                    return;
                }
            }
        }
    }

    protected void viewAvailableCourses() {
        printHeader("AVAILABLE COURSES");
        List<Course> courses = cs.getCoursesForStudent(student);
        if (courses.isEmpty()) {
            printInfo("No courses available for your year.");
            pause();
            return;
        }
        for (int i = 0; i < courses.size(); i++) {
            Course c = courses.get(i);
            System.out.printf("  [%d] %-35s %d cr  %d/%d spots  [%s]%n",
                    i + 1, c.getName(), c.getCredits(),
                    c.getEnrolledStudents().size(), c.getMaxStudents(),
                    c.getCourseType());
        }
        pause();
    }

    protected void registerCourse() {
        printHeader("REGISTER FOR COURSE");
        List<Course> courses = cs.getCoursesForStudent(student);
        if (courses.isEmpty()) {
            printInfo("No available courses.");
            pause();
            return;
        }
        for (int i = 0; i < courses.size(); i++)
            System.out.printf("  [%d] %s  (%d cr)%n", i + 1,
                    courses.get(i).getName(), courses.get(i).getCredits());
        int idx = readChoice(1, courses.size()) - 1;
        try {
            cs.registerStudent(student, courses.get(idx));
        } catch (CourseFullException | CreditLimitExceededException e) {
            printError(e.getMessage());
        }
        pause();
    }

    protected void dropCourse() {
        printHeader("DROP COURSE");
        List<Course> myCourses = student.getCourses();
        if (myCourses.isEmpty()) {
            printInfo("You are not enrolled in any courses.");
            pause();
            return;
        }
        for (int i = 0; i < myCourses.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, myCourses.get(i).getName());
        int idx = readChoice(1, myCourses.size()) - 1;
        cs.dropStudent(student, myCourses.get(idx));
        pause();
    }

    protected void viewMyCoursesAndMarks() {
        printHeader("MY COURSES & MARKS");
        if (student.getCourses().isEmpty()) {
            printInfo("No enrolled courses.");
            pause();
            return;
        }
        student.viewMarks();
        System.out.printf("%n  Current GPA : %.2f%n", student.getGpa());
        System.out.printf("  Total credits: %d / %d%n", student.getTotalCredits(), Student.MAX_CREDITS);
        pause();
    }

    protected void viewTranscript() {
        printHeader("TRANSCRIPT");
        rs.printTranscript(student);
        pause();
    }

    protected void rateTeacher() {
        printHeader("RATE A TEACHER");
        List<Teacher> teachers = student.getCourses().stream()
                .flatMap(c -> c.getTeachers().stream())
                .distinct().toList();
        if (teachers.isEmpty()) {
            printInfo("No teachers to rate.");
            pause();
            return;
        }
        for (int i = 0; i < teachers.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, teachers.get(i).getFullName());
        int idx = readChoice(1, teachers.size()) - 1;
        double score = readDouble("Score (1-5)", 1, 5);
        student.rateTeacher(teachers.get(idx), score);
        printSuccess("Rating submitted.");
        pause();
    }

    private void sendMessage() {
        printHeader("SEND MESSAGE");
        String login = readString("Receiver login");
        var receiver = university.patterns.singleton.Database.getInstance().findUserByLogin(login);
        if (receiver == null) {
            printError("User not found.");
            pause();
            return;
        }
        String content = readString("Message");
        ms.sendMessage(student, receiver, content);
        printSuccess("Message sent.");
        pause();
    }

    private void viewInboxStudent() {
        printHeader("INBOX");
        ms.printInbox(student);
        pause();
    }

    private void viewNotifications() {
        printHeader("NOTIFICATIONS");
        student.viewNotifications();
        pause();
    }
}