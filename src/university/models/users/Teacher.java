package university.models.users;

import university.enums.*;
import university.exceptions.MaxFailsReachedException;
import university.exceptions.NonResearcherException;
import university.exceptions.SupervisorRequirementException;
import university.models.courses.Course;
import university.models.courses.Mark;
import university.models.research.Researcher;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import java.util.*;

public class Teacher extends Employee implements Researcher, Comparable<Teacher> {
    private static final long serialVersionUID = 1L;

    private final TeacherPosition position;
    private double rating;
    private int ratingCount;
    private final List<Course> courses;
    private final List<ResearchPaper> papers;
    private final List<ResearchProject> projects;

    public Teacher(String id, String firstName, String lastName, String password,
                   Language language, double salary, String department, TeacherPosition position) {
        super(id, firstName, lastName, password, language, salary, department, UserRole.TEACHER);
        this.position = position;
        this.rating = 0.0;
        this.ratingCount = 0;
        this.courses = new ArrayList<>();
        this.papers = new ArrayList<>();
        this.projects = new ArrayList<>();
    }

    public void putMark(Student student, Course course, Mark mark) {
        if (!courses.contains(course)) {
            System.out.println("[Error] " + getFullName() + " is not assigned to " + course.getName());
            return;
        }
        try {
            student.receiveMark(course, mark);
            System.out.printf("[Mark] %s -> %s in '%s': %s%n",
                    getFullName(), student.getFullName(), course.getName(), mark);
        } catch (MaxFailsReachedException e) {
            System.out.println("[WARNING] " + e.getMessage());
        }
    }

    public void addCourse(Course course) {
        if (!courses.contains(course)) courses.add(course);
    }

    public void receiveRating(double score) {
        rating = (rating * ratingCount + score) / (++ratingCount);
    }

    public void validateSupervisorQualification() throws SupervisorRequirementException {
        if (calculateHIndex() < 3)
            throw new SupervisorRequirementException(getFullName(), calculateHIndex());
    }

    public void sendComplaint(Student student, Manager dean, String description, UrgencyLevel urgency) {
        String subject = "Complaint about student: " + student.getFullName();
        dean.receiveMessage(new university.communication.Message(this, dean, subject + " [" + urgency + "] - " + description));
        System.out.printf("[Complaint] %s filed a %s-urgency complaint about %s to dean %s%n",
                getFullName(), urgency, student.getFullName(), dean.getFullName());
    }

    @Override
    public int calculateHIndex() {
        List<Integer> cits = papers.stream()
                .map(ResearchPaper::getCitations)
                .sorted(Comparator.reverseOrder())
                .toList();
        int h = 0;
        for (int i = 0; i < cits.size(); i++) {
            if (cits.get(i) >= i + 1) h = i + 1;
            else break;
        }
        return h;
    }

    @Override
    public void printPapers(Comparator<ResearchPaper> comparator) {
        if (papers.isEmpty()) {
            System.out.println("  No papers yet.");
            return;
        }
        papers.stream().sorted(comparator)
                .forEach(p -> System.out.println("  " + p.getCitation(Format.PLAIN_TEXT)));
    }

    @Override
    public List<ResearchProject> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    @Override
    public List<ResearchPaper> getPapers() {
        return Collections.unmodifiableList(papers);
    }

    @Override
    public void addPaper(ResearchPaper paper) {
        if (!papers.contains(paper)) papers.add(paper);
    }

    @Override
    public void addToProject(ResearchProject project) {
        if (!projects.contains(project)) projects.add(project);
    }

    @Override
    public void joinProject(ResearchProject project) throws NonResearcherException {
        project.addParticipant(this);
    }

    @Override
    public void performDuties() {
        System.out.println("Teacher " + getFullName() + " is conducting classes and grading.");
    }

    public TeacherPosition getPosition() {
        return position;
    }

    public double getRating() {
        return rating;
    }

    public List<Course> getCourses() {
        return Collections.unmodifiableList(courses);
    }

    @Override
    public int compareTo(Teacher other) {
        return Double.compare(other.rating, this.rating);
    }

    @Override
    public String getInfo() {
        return String.format(
                "Teacher{%s, pos=%s, dept=%s, rating=%.2f, courses=%d, papers=%d, h-index=%d}",
                getFullName(), position, getDepartment(), rating,
                courses.size(), papers.size(), calculateHIndex());
    }

    @Override
    public String toString() {
        return super.toString() + " | " + position + " | Rating: " + String.format("%.2f", rating);
    }
}