package university.services;

import university.exceptions.CourseFullException;
import university.exceptions.CreditLimitExceededException;
import university.models.courses.Course;
import university.models.courses.Mark;
import university.models.users.GraduateStudent;
import university.models.users.Student;
import university.models.users.Teacher;
import university.patterns.singleton.Database;
import university.patterns.singleton.Logger;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class CourseService {

    private static CourseService instance;

    private CourseService() {}

    public static CourseService getInstance() {
        if (instance == null) instance = new CourseService();
        return instance;
    }

    public void registerStudent(Student student, Course course)
            throws CourseFullException, CreditLimitExceededException {
        if (!course.isApproved()) {
            System.out.println("[Error] Course '" + course.getName() + "' is not approved yet.");
            return;
        }
        if (!course.hasCapacity()) throw new CourseFullException(course.getName());
        student.registerCourse(course);
        Logger.getInstance().log(student.getId(),
                "Registered for course: " + course.getName());
        System.out.println("[OK] " + student.getFullName() + " enrolled in " + course.getName());
    }

    public void dropStudent(Student student, Course course) {
        student.dropCourse(course);
        Logger.getInstance().log(student.getId(), "Dropped course: " + course.getName());
        System.out.println("[OK] " + student.getFullName() + " dropped " + course.getName());
    }

    public void putMark(Teacher teacher, Student student, Course course, Mark mark) {
        teacher.putMark(student, course, mark);
        Logger.getInstance().log(teacher.getId(),
                "Put mark for " + student.getFullName()
                        + " in " + course.getName() + ": " + mark);
    }

    public void addCourse(Course course) {
        Database.getInstance().addCourse(course);
        Logger.getInstance().log("SYSTEM", "New course added: " + course.getName());
    }

    public void approveCourse(Course course) {
        course.setApproved(true);
        Logger.getInstance().log("SYSTEM", "Course approved: " + course.getName());
        System.out.println("[Approved] " + course.getName());
    }

    public void assignTeacher(Teacher teacher, Course course) {
        course.addTeacher(teacher);
        Logger.getInstance().log(teacher.getId(), "Assigned to course: " + course.getName());
        System.out.println("[Assigned] " + teacher.getFullName() + " -> " + course.getName());
    }

    public List<Course> getApprovedCourses() {
        return Database.getInstance().getApprovedCourses();
    }

    public List<Course> getCoursesForStudent(Student student) {
        List<Course> approved = Database.getInstance().getApprovedCourses();
        if (student instanceof GraduateStudent) {
            return approved;
        }
        return approved.stream()
                .filter(c -> c.getForYear() == student.getYearOfStudy())
                .collect(Collectors.toList());
    }

    public List<Student> getStudentsSortedByGpa(Course course) {
        return course.getEnrolledStudents().stream()
                .sorted(Comparator.comparingDouble(Student::getGpa).reversed())
                .collect(Collectors.toList());
    }

    public void printCourseInfo(Course course) {
        System.out.println("=== Course Info ===");
        System.out.println(course);
        System.out.println("  Lecture teacher : " + (course.getLectureTeacher() != null
                ? course.getLectureTeacher().getFullName() : "TBA"));
        System.out.println("  Practice teacher: " + (course.getPracticeTeacher() != null
                ? course.getPracticeTeacher().getFullName() : "TBA"));
        System.out.println("  Enrolled        : " + course.getEnrolledStudents().size()
                + " / " + course.getMaxStudents());
    }

    public void printStudentsInCourse(Course course) {
        System.out.println("=== Students in '" + course.getName() + "' ===");
        if (course.getEnrolledStudents().isEmpty()) {
            System.out.println("  No students enrolled.");
            return;
        }
        course.getEnrolledStudents().forEach(s ->
                System.out.printf("  %-30s GPA: %.2f%n", s.getFullName(), s.getGpa()));
    }
}