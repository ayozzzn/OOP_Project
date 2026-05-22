package university.models.courses;

import university.models.users.Student;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public class Transcript implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Student student;
    private final Map<Course, Mark> marks;

    public Transcript(Student student) {
        this.student = student;
        this.marks = new LinkedHashMap<>();
    }

    public void addMark(Course course, Mark mark) {
        marks.put(course, mark);
    }

    public Mark getMark(Course course) {
        return marks.get(course);
    }

    public double getGPA() {
        if (marks.isEmpty()) return 0.0;
        double totalPoints = 0.0;
        int totalCredits = 0;
        for (Map.Entry<Course, Mark> entry : marks.entrySet()) {
            int credits = entry.getKey().getCredits();
            totalPoints += entry.getValue().calculateGPA() * credits;
            totalCredits += credits;
        }
        return totalCredits == 0 ? 0.0 : totalPoints / totalCredits;
    }

    public int getTotalCreditsEarned() {
        return marks.entrySet().stream()
                .filter(e -> e.getValue().isPassed())
                .mapToInt(e -> e.getKey().getCredits())
                .sum();
    }

    public String generate() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TRANSCRIPT ===\nStudent: ").append(student.getFullName())
          .append("\nID: ").append(student.getId())
          .append("\nMajor: ").append(student.getMajor()).append("\n\n");
        sb.append(String.format("%-35s %-6s %-8s %-6s\n", "Course", "Cr.", "Grade", "GPA"));
        sb.append("-".repeat(60)).append("\n");
        for (Map.Entry<Course, Mark> entry : marks.entrySet()) {
            Course course = entry.getKey();
            Mark mark = entry.getValue();
            sb.append(String.format("%-35s %-6d %-8s %.2f\n",
                    course.getName(), course.getCredits(),
                    mark.getLetterGrade(), mark.calculateGPA()));
        }
        sb.append("-".repeat(60)).append("\n");
        sb.append(String.format("Cumulative GPA: %.2f | Credits Earned: %d\n",
                getGPA(), getTotalCreditsEarned()));
        return sb.toString();
    }

    public Map<Course, Mark> getMarks() {
        return Map.copyOf(marks);
    }

    public Student getStudent() {
        return student;
    }
}