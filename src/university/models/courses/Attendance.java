package university.models.courses;

import university.models.users.Student;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Attendance {
    private final Student student;
    private final Course course;
    private final Map<LocalDate, Boolean> records;

    public Attendance(Student student, Course course) {
        this.student = student;
        this.course = course;
        this.records = new HashMap<>();
    }

    public void markPresent(LocalDate date) { records.put(date, true); }
    public void markAbsent(LocalDate date) { records.put(date, false); }
    public int getTotalClasses() { return records.size(); }
    public int getAttendedClasses() { return (int) records.values().stream().filter(Boolean::booleanValue).count(); }
    public double getAttendancePercentage() {
        if (records.isEmpty()) return 0.0;
        return (double) getAttendedClasses() / getTotalClasses() * 100.0;
    }
    public boolean isBelowMinimum(double minimumPercent) { return getAttendancePercentage() < minimumPercent; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public Map<LocalDate, Boolean> getRecords() { return Map.copyOf(records); }
    @Override
    public String toString() {
        return String.format("Attendance[%s -> %s]: %d/%d (%.1f%%)",
                student.getFullName(), course.getName(), getAttendedClasses(), getTotalClasses(), getAttendancePercentage());
    }
}