package university.patterns.singleton;

import university.communication.News;
import university.communication.SupportRequest;
import university.models.courses.Course;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import university.models.users.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Database implements Serializable {
    private static final long serialVersionUID = 1L;

    private static Database instance;

    private final List<User> users;
    private final List<Course> courses;
    private final List<News> newsList;
    private final List<SupportRequest> supportRequests;
    private final List<ResearchPaper> allPapers;
    private final List<ResearchProject> allProjects;

    private Database() {
        users = new ArrayList<>();
        courses = new ArrayList<>();
        newsList = new ArrayList<>();
        supportRequests = new ArrayList<>();
        allPapers = new ArrayList<>();
        allProjects = new ArrayList<>();
    }

    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    public static void setInstance(Database db) {
        instance = db;
    }

    public void addUser(User user) {
        if (findUserById(user.getId()) == null) users.add(user);
    }

    public void removeUser(User user) {
        users.remove(user);
    }

    public User findUserById(String id) {
        return users.stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
    }

    public User findUserByLogin(String login) {
        return users.stream().filter(u -> u.getLogin().equals(login)).findFirst().orElse(null);
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    public List<Student> getStudents() {
        return users.stream().filter(u -> u instanceof Student && !(u instanceof GraduateStudent))
                .map(u -> (Student) u).collect(java.util.stream.Collectors.toList());
    }

    public List<GraduateStudent> getGraduateStudents() {
        return users.stream().filter(u -> u instanceof GraduateStudent)
                .map(u -> (GraduateStudent) u).collect(java.util.stream.Collectors.toList());
    }

    public List<Teacher> getTeachers() {
        return users.stream().filter(u -> u instanceof Teacher)
                .map(u -> (Teacher) u).collect(java.util.stream.Collectors.toList());
    }

    public List<Manager> getManagers() {
        return users.stream().filter(u -> u instanceof Manager)
                .map(u -> (Manager) u).collect(java.util.stream.Collectors.toList());
    }

    public List<Admin> getAdmins() {
        return users.stream().filter(u -> u instanceof Admin)
                .map(u -> (Admin) u).collect(java.util.stream.Collectors.toList());
    }

    public List<TechSupportSpecialist> getTechSupports() {
        return users.stream().filter(u -> u instanceof TechSupportSpecialist)
                .map(u -> (TechSupportSpecialist) u).collect(java.util.stream.Collectors.toList());
    }

    public void addCourse(Course course) {
        if (!courses.contains(course)) courses.add(course);
    }

    public void removeCourse(Course course) {
        courses.remove(course);
    }

    public Course findCourseById(String id) {
        return courses.stream().filter(c -> c.getId().equals(id)).findFirst().orElse(null);
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    public List<Course> getApprovedCourses() {
        return courses.stream().filter(Course::isApproved).collect(java.util.stream.Collectors.toList());
    }

    public void addNews(News news) {
        newsList.add(news);
    }

    public List<News> getNewsList() {
        return newsList.stream()
                .sorted((a, b) -> {
                    if (a.isPinned() && !b.isPinned()) return -1;
                    if (!a.isPinned() && b.isPinned()) return 1;
                    return b.getDate().compareTo(a.getDate());
                }).collect(java.util.stream.Collectors.toList());
    }

    public void addSupportRequest(SupportRequest req) {
        supportRequests.add(req);
    }

    public List<SupportRequest> getSupportRequests() {
        return Collections.unmodifiableList(supportRequests);
    }

    public void addPaper(ResearchPaper paper) {
        if (!allPapers.contains(paper)) allPapers.add(paper);
    }

    public void addProject(ResearchProject project) {
        if (!allProjects.contains(project)) allProjects.add(project);
    }

    public List<ResearchPaper> getAllPapers() {
        return Collections.unmodifiableList(allPapers);
    }

    public List<ResearchProject> getAllProjects() {
        return Collections.unmodifiableList(allProjects);
    }

    @Override
    public String toString() {
        return String.format("Database{users=%d, courses=%d, news=%d, papers=%d, projects=%d}",
                users.size(), courses.size(), newsList.size(), allPapers.size(), allProjects.size());
    }
}