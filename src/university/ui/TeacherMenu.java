package university.ui;

import university.enums.UrgencyLevel;
import university.models.courses.Course;
import university.models.courses.Mark;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import university.models.users.Manager;
import university.models.users.Student;
import university.models.users.Teacher;
import university.patterns.observer.NewsPublisher;
import university.patterns.singleton.Database;
import university.services.*;
import java.time.LocalDate;
import java.util.List;

public class TeacherMenu extends BaseMenu {

    private final Teacher teacher;
    private final CourseService cs = CourseService.getInstance();
    private final ReportService rs = ReportService.getInstance();
    private final ResearchService resSvc = ResearchService.getInstance();
    private final MessageService ms = MessageService.getInstance();
    private final NotificationService notifSvc = NotificationService.getInstance();
    private final ScheduleService schedSvc = ScheduleService.getInstance();
    private final AuthService auth = AuthService.getInstance();

    public TeacherMenu(Teacher teacher) {
        this.teacher = teacher;
    }

    @Override
    public void show() {
        while (true) {
            printHeader("TEACHER  —  " + teacher.getFullName() + "  [" + teacher.getPosition() + "]");
            printOption(1, "My courses");
            printOption(2, "Students in a course");
            printOption(3, "Put / update mark");
            printOption(4, "Course mark statistics");
            printSeparator();
            printOption(5, "My research papers");
            printOption(6, "Publish a paper");
            printOption(7, "My research projects");
            printOption(8, "Top cited researchers");
            printSeparator();
            printOption(9, "Send complaint about student  ⚠");
            printOption(10, "Send message");
            printOption(11, "Inbox");
            printOption(12, "Notifications");
            printOption(13, "My profile & rating");
            printOption(14, "View schedule");
            printOption(0, "Logout");
            printSeparator();

            switch (readChoice(0, 14)) {
                case 1 -> viewMyCourses();
                case 2 -> viewStudentsInCourse();
                case 3 -> putMark();
                case 4 -> courseMarkStats();
                case 5 -> viewPapers();
                case 6 -> publishPaper();
                case 7 -> viewProjects();
                case 8 -> topCited();
                case 9 -> sendComplaint();
                case 10 -> sendMessage();
                case 11 -> viewInbox();
                case 12 -> viewNotifications();
                case 13 -> viewProfile();
                case 14 -> viewSchedule();
                case 0 -> {
                    auth.logout();
                    return;
                }
            }
        }
    }

    private void viewMyCourses() {
        printHeader("MY COURSES");
        List<Course> courses = teacher.getCourses();
        if (courses.isEmpty()) {
            printInfo("No assigned courses.");
            pause();
            return;
        }
        courses.forEach(c -> cs.printCourseInfo(c));
        pause();
    }

    private void viewStudentsInCourse() {
        printHeader("STUDENTS IN COURSE");
        Course course = pickMyCourse();
        if (course == null) return;
        cs.printStudentsInCourse(course);
        pause();
    }

    private void putMark() {
        printHeader("PUT / UPDATE MARK");
        Course course = pickMyCourse();
        if (course == null) return;

        List<Student> students = course.getEnrolledStudents();
        if (students.isEmpty()) {
            printInfo("No students enrolled.");
            pause();
            return;
        }

        for (int i = 0; i < students.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, students.get(i).getFullName());

        int idx = readChoice(1, students.size()) - 1;
        Student student = students.get(idx);

        System.out.println("  Enter scores (0–100):");
        double a1 = readDouble("Attestation 1", 0, 100);
        double a2 = readDouble("Attestation 2", 0, 100);
        double final_ = readDouble("Final exam", 0, 100);

        cs.putMark(teacher, student, course, new Mark(a1, a2, final_));
        pause();
    }

    private void courseMarkStats() {
        printHeader("MARK STATISTICS");
        Course course = pickMyCourse();
        if (course == null) return;
        rs.printCourseMarkStatistics(course);
        rs.printGradeDistribution(course);
        pause();
    }

    private void viewPapers() {
        printHeader("MY RESEARCH PAPERS");
        List<ResearchPaper> papers = teacher.getPapers();
        if (papers.isEmpty()) {
            printInfo("No papers yet.");
            pause();
            return;
        }
        papers.forEach(p -> System.out.println("  " + p));
        System.out.printf("%n  H-Index: %d%n", teacher.calculateHIndex());
        pause();
    }

    private void publishPaper() {
        printHeader("PUBLISH A PAPER");
        String title = readString("Title");
        String journal = readString("Journal name");
        int pages = (int) readDouble("Pages", 1, 500);
        String doi = readString("DOI");

        ResearchPaper paper = new ResearchPaper(title, journal, pages, LocalDate.now(), doi);
        paper.addAuthor(teacher);

        List<NewsPublisher> journals = notifSvc.getJournals();
        NewsPublisher publisher = null;
        if (!journals.isEmpty()) {
            printInfo("Select a journal publisher, or 0 to publish standalone:");
            for (int i = 0; i < journals.size(); i++)
                System.out.printf("  [%d] %s%n", i + 1, journals.get(i).getJournalName());
            int choice = readChoice(0, journals.size());
            if (choice > 0) publisher = journals.get(choice - 1);
        }

        resSvc.publishPaper(teacher, paper, publisher);
        printSuccess("Paper published.");
        pause();
    }

    private void viewProjects() {
        printHeader("RESEARCH PROJECTS");
        List<ResearchProject> projects = teacher.getProjects();
        if (projects.isEmpty()) {
            printInfo("No research projects.");
            pause();
            return;
        }
        projects.forEach(p -> System.out.println("  " + p));
        pause();
    }

    private void topCited() {
        printHeader("TOP CITED RESEARCHERS");
        resSvc.printTopCitedResearchers();
        pause();
    }

    private void sendComplaint() {
        printHeader("SEND COMPLAINT TO DEAN");

        List<Student> allStudents = teacher.getCourses().stream()
                .flatMap(c -> c.getEnrolledStudents().stream())
                .distinct().toList();
        if (allStudents.isEmpty()) {
            printInfo("No students in your courses.");
            pause();
            return;
        }

        System.out.println("  Select student:");
        for (int i = 0; i < allStudents.size(); i++)
            System.out.printf("  [%d] %s  GPA=%.2f%n",
                    i + 1, allStudents.get(i).getFullName(), allStudents.get(i).getGpa());
        int sIdx = readChoice(1, allStudents.size()) - 1;
        Student student = allStudents.get(sIdx);

        List<Manager> managers = Database.getInstance().getManagers();
        if (managers.isEmpty()) {
            printError("No managers found.");
            pause();
            return;
        }
        System.out.println("  Select dean/manager:");
        for (int i = 0; i < managers.size(); i++)
            System.out.printf("  [%d] %s  [%s]%n",
                    i + 1, managers.get(i).getFullName(), managers.get(i).getManagerType());
        int mIdx = readChoice(1, managers.size()) - 1;
        Manager dean = managers.get(mIdx);

        String description = readString("Complaint description");

        printOption(1, "LOW");
        printOption(2, "MEDIUM");
        printOption(3, "HIGH");
        UrgencyLevel urgency = switch (readChoice(1, 3)) {
            case 2 -> UrgencyLevel.MEDIUM;
            case 3 -> UrgencyLevel.HIGH;
            default -> UrgencyLevel.LOW;
        };

        teacher.sendComplaint(student, dean, description, urgency);
        printSuccess("Complaint sent to " + dean.getFullName() + ".");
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
        ms.sendMessage(teacher, receiver, content);
        printSuccess("Message sent.");
        pause();
    }

    private void viewInbox() {
        printHeader("INBOX");
        ms.printInbox(teacher);
        pause();
    }

    private void viewNotifications() {
        printHeader("NOTIFICATIONS");
        teacher.viewNotifications();
        pause();
    }

    private void viewProfile() {
        printHeader("MY PROFILE");
        System.out.println(teacher.getInfo());
        rs.printTeacherReport(teacher);
        pause();
    }

    private void viewSchedule() {
        printHeader("MY SCHEDULE");
        var lessons = schedSvc.getLessonsForTeacher(teacher);
        if (lessons.isEmpty()) {
            printInfo("No scheduled lessons.");
        } else {
            lessons.stream()
                    .sorted(java.util.Comparator.comparing(
                            university.models.courses.Lesson::getDateTime))
                    .forEach(l -> System.out.println("  " + l));
        }
        pause();
    }

    private Course pickMyCourse() {
        List<Course> courses = teacher.getCourses();
        if (courses.isEmpty()) {
            printInfo("No assigned courses.");
            pause();
            return null;
        }
        for (int i = 0; i < courses.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, courses.get(i).getName());
        int idx = readChoice(1, courses.size()) - 1;
        return courses.get(idx);
    }
}