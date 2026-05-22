package university.utils;

import university.models.courses.Course;
import university.models.research.ResearchPaper;
import university.models.users.Student;
import university.models.users.Teacher;
import university.models.users.User;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class RegexSearch {

    private RegexSearch() {}

    private static boolean matches(String text, String regex) {
        if (text == null || regex == null) return false;
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE)
                      .matcher(text)
                      .find();
    }

    public static List<User> searchUsersByName(List<User> users, String regex) {
        return users.stream()
                .filter(u -> matches(u.getFullName(), regex))
                .collect(Collectors.toList());
    }

    public static List<Student> searchStudentsByMajor(List<Student> students, String regex) {
        return students.stream()
                .filter(s -> matches(s.getMajor(), regex))
                .collect(Collectors.toList());
    }

    public static List<Teacher> searchTeachersByDepartment(List<Teacher> teachers, String regex) {
        return teachers.stream()
                .filter(t -> matches(t.getDepartment(), regex))
                .collect(Collectors.toList());
    }

    public static List<Course> searchCoursesByName(List<Course> courses, String regex) {
        return courses.stream()
                .filter(c -> matches(c.getName(), regex))
                .collect(Collectors.toList());
    }

    public static List<Course> searchCoursesByCode(List<Course> courses, String regex) {
        return courses.stream()
                .filter(c -> matches(c.getCode(), regex))
                .collect(Collectors.toList());
    }

    public static List<Course> searchCoursesByMajor(List<Course> courses, String regex) {
        return courses.stream()
                .filter(c -> matches(c.getForMajor(), regex))
                .collect(Collectors.toList());
    }

    public static List<ResearchPaper> searchPapersByTitle(List<ResearchPaper> papers, String regex) {
        return papers.stream()
                .filter(p -> matches(p.getTitle(), regex))
                .collect(Collectors.toList());
    }

    public static List<ResearchPaper> searchPapersByJournal(List<ResearchPaper> papers, String regex) {
        return papers.stream()
                .filter(p -> matches(p.getJournal(), regex))
                .collect(Collectors.toList());
    }

    public static List<ResearchPaper> searchPapersByDoi(List<ResearchPaper> papers, String regex) {
        return papers.stream()
                .filter(p -> matches(p.getDoi(), regex))
                .collect(Collectors.toList());
    }
}