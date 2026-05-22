package university.services;

import university.models.courses.Course;
import university.models.courses.Mark;
import university.models.users.Student;
import university.models.users.Teacher;
import university.patterns.singleton.Database;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportService {

    private static ReportService instance;

    private ReportService() {}

    public static ReportService getInstance() {
        if (instance == null) instance = new ReportService();
        return instance;
    }

    public void printTranscript(Student student) {
        System.out.println(student.getTranscript().generate());
    }

    public void printAllStudentsSortedByGpa() {
        System.out.println("=== All Students by GPA (desc) ===");
        List<Student> all = Database.getInstance().getStudents();
        if (all.isEmpty()) {
            System.out.println("  No students.");
            return;
        }
        all.stream().sorted()
                .forEach(s -> System.out.printf("  %-30s GPA: %.2f  Major: %s%n",
                        s.getFullName(), s.getGpa(), s.getMajor()));
    }

    public void printAllStudentsAlphabetically() {
        System.out.println("=== All Students (Alphabetical) ===");
        Database.getInstance().getStudents().stream()
                .sorted(Comparator.comparing(Student::getFullName))
                .forEach(s -> System.out.printf("  %-30s GPA: %.2f%n",
                        s.getFullName(), s.getGpa()));
    }

    public void printCourseMarkStatistics(Course course) {
        List<Mark> marks = course.getEnrolledStudents().stream()
                .map(s -> s.getMarks().get(course))
                .filter(m -> m != null)
                .collect(Collectors.toList());

        if (marks.isEmpty()) {
            System.out.println("  No marks yet for " + course.getName());
            return;
        }

        double avg = marks.stream().mapToDouble(Mark::getTotalScore).average().orElse(0);
        double max = marks.stream().mapToDouble(Mark::getTotalScore).max().orElse(0);
        double min = marks.stream().mapToDouble(Mark::getTotalScore).min().orElse(0);
        long passed = marks.stream().filter(Mark::isPassed).count();

        System.out.println("=== Mark Statistics: " + course.getName() + " ===");
        System.out.printf("  Students: %d | Passed: %d | Failed: %d%n",
                marks.size(), passed, marks.size() - passed);
        System.out.printf("  Avg: %.1f | Max: %.1f | Min: %.1f%n", avg, max, min);
    }

    public void printGradeDistribution(Course course) {
        System.out.println("=== Grade Distribution: " + course.getName() + " ===");
        Map<String, Long> dist = course.getEnrolledStudents().stream()
                .map(s -> s.getMarks().get(course))
                .filter(m -> m != null)
                .collect(Collectors.groupingBy(Mark::getLetterGrade, Collectors.counting()));
        if (dist.isEmpty()) {
            System.out.println("  No grades yet.");
            return;
        }
        dist.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> System.out.printf("  %s : %d student(s)%n", e.getKey(), e.getValue()));
    }

    public void printTeachersSortedByRating() {
        System.out.println("=== Teachers by Rating (desc) ===");
        Database.getInstance().getTeachers().stream()
                .sorted()
                .forEach(t -> System.out.printf("  %-30s Rating: %.2f  Pos: %s%n",
                        t.getFullName(), t.getRating(), t.getPosition()));
    }

    public void printTeacherReport(Teacher teacher) {
        System.out.println("=== Teacher Report: " + teacher.getFullName() + " ===");
        System.out.println("  Position : " + teacher.getPosition());
        System.out.println("  Dept     : " + teacher.getDepartment());
        System.out.println("  Rating   : " + String.format("%.2f", teacher.getRating()));
        System.out.println("  Courses  : " + teacher.getCourses().size());
        System.out.println("  Papers   : " + teacher.getPapers().size());
        System.out.println("  H-Index  : " + teacher.calculateHIndex());
        if (!teacher.getCourses().isEmpty()) {
            System.out.println("  -- Course statistics --");
            teacher.getCourses().forEach(c -> {
                System.out.println("    Course: " + c.getName());
                printCourseMarkStatistics(c);
            });
        }
    }

    public void printUniversitySummary() {
        Database db = Database.getInstance();
        System.out.println("=== University Summary ===");
        System.out.printf("  Students          : %d%n", db.getStudents().size());
        System.out.printf("  Graduate students : %d%n", db.getGraduateStudents().size());
        System.out.printf("  Teachers          : %d%n", db.getTeachers().size());
        System.out.printf("  Managers          : %d%n", db.getManagers().size());
        System.out.printf("  Tech Support      : %d%n", db.getTechSupports().size());
        System.out.printf("  Courses (total)   : %d%n", db.getCourses().size());
        System.out.printf("  Approved courses  : %d%n", db.getApprovedCourses().size());
        System.out.printf("  Research papers   : %d%n", db.getAllPapers().size());
        System.out.printf("  Research projects : %d%n", db.getAllProjects().size());
        System.out.printf("  News items        : %d%n", db.getNewsList().size());
    }
}