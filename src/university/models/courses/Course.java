package university.models.courses;

import university.enums.CourseType;
import university.models.users.Student;
import university.models.users.Teacher;
import java.io.Serializable;
import java.util.*;

public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int idCounter = 1;
    
    private final String id;
    private String name;
    private String code;
    private int credits;
    private CourseType courseType;
    private int maxStudents;
    private boolean approved;
    private int forYear;
    private String forMajor;
    private Teacher lectureTeacher;
    private Teacher practiceTeacher;
    private final List<Lesson> lessons;
    private final List<Student> enrolledStudents;
    private final List<Teacher> teachers;

    public Course(String name, String code, int credits, CourseType courseType, int maxStudents, int forYear, String forMajor) {
        this.id = "CRS-" + String.format("%03d", idCounter++);
        this.name = name;
        this.code = code;
        this.credits = credits;
        this.courseType = courseType;
        this.maxStudents = maxStudents;
        this.forYear = forYear;
        this.forMajor = forMajor;
        this.approved = false;
        this.lessons = new ArrayList<>();
        this.enrolledStudents = new ArrayList<>();
        this.teachers = new ArrayList<>();
    }

    public void addTeacher(Teacher teacher) {
        if (!teachers.contains(teacher)) {
            teachers.add(teacher);
            teacher.addCourse(this);
        }
    }
    
    public boolean hasCapacity() { return enrolledStudents.size() < maxStudents; }
    public int getAvailableSpots() { return maxStudents - enrolledStudents.size(); }
    public void addLesson(Lesson lesson) { lessons.add(lesson); }
    public void enrollStudent(Student student) { if (!enrolledStudents.contains(student)) enrolledStudents.add(student); }
    public void unenrollStudent(Student student) { enrolledStudents.remove(student); }
    
    public CourseType getEffectiveType(String studentMajor) {
        if (courseType == CourseType.FREE_ELECTIVE) return CourseType.FREE_ELECTIVE;
        if (forMajor == null || forMajor.isEmpty()) return courseType;
        if (forMajor.equalsIgnoreCase(studentMajor)) return courseType;
        return CourseType.FREE_ELECTIVE;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public int getCredits() { return credits; }
    public CourseType getCourseType() { return courseType; }
    public int getMaxStudents() { return maxStudents; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    public int getForYear() { return forYear; }
    public String getForMajor() { return forMajor; }
    public Teacher getLectureTeacher() { return lectureTeacher; }
    public void setLectureTeacher(Teacher lectureTeacher) { this.lectureTeacher = lectureTeacher; }
    public Teacher getPracticeTeacher() { return practiceTeacher; }
    public void setPracticeTeacher(Teacher practiceTeacher) { this.practiceTeacher = practiceTeacher; }
    public List<Lesson> getLessons() { return List.copyOf(lessons); }
    public List<Student> getEnrolledStudents() { return List.copyOf(enrolledStudents); }
    public List<Teacher> getTeachers() { return List.copyOf(teachers); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course other = (Course) o;
        if (id == null || other.id == null) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        if (id == null) return super.hashCode();
        return id.hashCode();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %d cr | %d/%d students", id, name, code, credits, enrolledStudents.size(), maxStudents);
    }
}