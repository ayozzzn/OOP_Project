package university.models.courses;

import university.models.users.Student;
import java.time.LocalDate;

public class Enrollment {
    private final String id;
    private final Student student;
    private final Course course;
    private final LocalDate enrollmentDate;
    private boolean active;

    public Enrollment(Student student, Course course) {
        this.id = "ENR-" + System.nanoTime();
        this.student = student;
        this.course = course;
        this.enrollmentDate = LocalDate.now();
        this.active = true;
    }

    public void drop() { this.active = false; }
    public String getId() { return id; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    @Override
    public String toString() {
        return String.format("Enrollment[%s]: %s -> %s (%s)", id, student.getFullName(), course.getName(), enrollmentDate);
    }
}