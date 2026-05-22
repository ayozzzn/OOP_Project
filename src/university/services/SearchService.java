package university.services;

import university.models.courses.Course;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import university.models.users.*;
import university.patterns.singleton.Database;
import university.utils.RegexSearch;
import java.util.List;

public class SearchService {

    private static SearchService instance;

    private SearchService() {}

    public static SearchService getInstance() {
        if (instance == null) instance = new SearchService();
        return instance;
    }

    public List<User> findUsersByName(String regex) {
        List<User> result = RegexSearch.searchUsersByName(Database.getInstance().getUsers(), regex);
        printHeader("Users matching \"" + regex + "\"", result.size());
        result.forEach(u -> System.out.println("  " + u));
        return result;
    }

    public List<Student> findStudentsByMajor(String regex) {
        List<Student> result = RegexSearch.searchStudentsByMajor(
                Database.getInstance().getStudents(), regex);
        printHeader("Students with major matching \"" + regex + "\"", result.size());
        result.forEach(s -> System.out.printf("  %-30s  Major: %s  GPA: %.2f%n",
                s.getFullName(), s.getMajor(), s.getGpa()));
        return result;
    }

    public List<Teacher> findTeachersByDepartment(String regex) {
        List<Teacher> result = RegexSearch.searchTeachersByDepartment(
                Database.getInstance().getTeachers(), regex);
        printHeader("Teachers in department matching \"" + regex + "\"", result.size());
        result.forEach(t -> System.out.printf("  %-30s  Dept: %s  Rating: %.2f%n",
                t.getFullName(), t.getDepartment(), t.getRating()));
        return result;
    }

    public List<Course> findCoursesByName(String regex) {
        List<Course> result = RegexSearch.searchCoursesByName(
                Database.getInstance().getCourses(), regex);
        printHeader("Courses matching \"" + regex + "\"", result.size());
        result.forEach(c -> System.out.println("  " + c));
        return result;
    }

    public List<Course> findCoursesByCode(String regex) {
        List<Course> result = RegexSearch.searchCoursesByCode(
                Database.getInstance().getCourses(), regex);
        printHeader("Courses with code matching \"" + regex + "\"", result.size());
        result.forEach(c -> System.out.println("  " + c));
        return result;
    }

    public List<Course> findCoursesByMajor(String regex) {
        List<Course> result = RegexSearch.searchCoursesByMajor(
                Database.getInstance().getCourses(), regex);
        printHeader("Courses for major matching \"" + regex + "\"", result.size());
        result.forEach(c -> System.out.println("  " + c));
        return result;
    }

    public List<ResearchPaper> findPapersByTitle(String regex) {
        List<ResearchPaper> result = RegexSearch.searchPapersByTitle(
                Database.getInstance().getAllPapers(), regex);
        printHeader("Papers with title matching \"" + regex + "\"", result.size());
        result.forEach(p -> System.out.println("  " + p));
        return result;
    }

    public List<ResearchPaper> findPapersByJournal(String regex) {
        List<ResearchPaper> result = RegexSearch.searchPapersByJournal(
                Database.getInstance().getAllPapers(), regex);
        printHeader("Papers in journal matching \"" + regex + "\"", result.size());
        result.forEach(p -> System.out.println("  " + p));
        return result;
    }

    public List<ResearchProject> findProjectsByTopic(String regex) {
        List<ResearchProject> allProjects = Database.getInstance().getAllProjects();
        List<ResearchProject> result = allProjects.stream()
                .filter(p -> p.getTopic().toLowerCase()
                              .matches(".*" + regex.toLowerCase() + ".*"))
                .toList();
        printHeader("Projects with topic matching \"" + regex + "\"", result.size());
        result.forEach(p -> System.out.println("  " + p));
        return result;
    }

    private void printHeader(String label, int count) {
        System.out.println("=== " + label + " [" + count + " found] ===");
    }
}