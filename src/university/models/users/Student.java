package university.models.users;

import university.enums.Language;
import university.enums.UserRole;
import university.exceptions.CreditLimitExceededException;
import university.exceptions.MaxFailsReachedException;
import university.models.courses.Course;
import university.models.courses.Mark;
import university.models.courses.Transcript;
import java.io.Serializable;
import java.util.*;

public class Student extends User implements Comparable<Student>, Serializable {
    private static final long serialVersionUID = 1L;

    public static final int MAX_CREDITS = 21;
    public static final int MAX_FAILS = 3;

    private final String major;
    private final int yearOfStudy;
    private double gpa;
    private int totalCredits;
    private int failCount;
    private final Transcript transcript;
    private final List<Course> courses;
    private final Map<Course, Mark> marks;

    public Student(String id, String firstName, String lastName, String password,
                   Language language, int yearOfStudy, String major) {
        super(id, firstName, lastName, password, language, UserRole.STUDENT);
        this.yearOfStudy = yearOfStudy;
        this.major = major;
        this.transcript = new Transcript(this);
        this.courses = new ArrayList<>();
        this.marks = new HashMap<>();
        this.gpa = 0.0;
        this.totalCredits = 0;
        this.failCount = 0;
    }

    public void registerCourse(Course course) throws CreditLimitExceededException {
        int newTotal = totalCredits + course.getCredits();
        if (newTotal > MAX_CREDITS)
            throw new CreditLimitExceededException(newTotal, MAX_CREDITS);
        if (!courses.contains(course)) {
            courses.add(course);
            course.enrollStudent(this);
            totalCredits += course.getCredits();
        }
    }

    public void dropCourse(Course course) {
        if (courses.remove(course)) {
            course.unenrollStudent(this);
            totalCredits = Math.max(0, totalCredits - course.getCredits());
        }
    }

    public void receiveMark(Course course, Mark mark) throws MaxFailsReachedException {
        boolean wasFailing = marks.containsKey(course) && marks.get(course).isFail();
        marks.put(course, mark);
        transcript.addMark(course, mark);

        if (mark.isFail() && !wasFailing) {
            failCount++;
            if (failCount >= MAX_FAILS) {
                throw new MaxFailsReachedException(getFullName(), failCount);
            }
        } else if (!mark.isFail() && wasFailing) {
            failCount = Math.max(0, failCount - 1);
        }
        recalculateGpa();
    }

    private void recalculateGpa() {
        if (marks.isEmpty()) {
            gpa = 0.0;
            return;
        }
        double totalPoints = 0.0;
        int totalCreds = 0;
        for (Map.Entry<Course, Mark> e : marks.entrySet()) {
            int cr = e.getKey().getCredits();
            totalPoints += e.getValue().calculateGPA() * cr;
            totalCreds += cr;
        }
        gpa = totalCreds == 0 ? 0.0 : totalPoints / totalCreds;
    }

    public void viewTranscript() {
        System.out.println(transcript.generate());
    }

    public void viewMarks() {
        if (marks.isEmpty()) {
            System.out.println("  No marks yet.");
            return;
        }
        System.out.println("Marks for " + getFullName() + ":");
        marks.forEach((c, m) -> System.out.printf("  %-35s %s%n", c.getName(), m));
    }

    public void rateTeacher(Teacher teacher, double score) {
        if (score < 1 || score > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return;
        }
        teacher.receiveRating(score);
        System.out.printf("[Rated] %s rated teacher %s: %.1f/5%n",
                getFullName(), teacher.getFullName(), score);
    }

    public double getGpa() {
        return gpa;
    }

    public String getMajor() {
        return major;
    }

    public int getYearOfStudy() {
        return yearOfStudy;
    }

    public int getTotalCredits() {
        return totalCredits;
    }

    public int getFailCount() {
        return failCount;
    }

    public Transcript getTranscript() {
        return transcript;
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public Map<Course, Mark> getMarks() {
        return Collections.unmodifiableMap(marks);
    }

    @Override
    public int compareTo(Student other) {
        return Double.compare(other.gpa, this.gpa);
    }

    @Override
    public String getInfo() {
        return String.format("Student{%s, year=%d, major=%s, gpa=%.2f, credits=%d, fails=%d}",
                getFullName(), yearOfStudy, major, gpa, totalCredits, failCount);
    }

    @Override
    public String toString() {
        return super.toString()
                + " | Major: " + major
                + " | Year: " + yearOfStudy
                + " | GPA: " + String.format("%.2f", gpa);
    }
}