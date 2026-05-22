package university.models.users;

import university.enums.DegreeType;
import university.enums.Format;
import university.enums.Language;
import university.enums.UserRole;
import university.exceptions.NonResearcherException;
import university.exceptions.SupervisorRequirementException;
import university.models.research.Researcher;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import java.util.*;

public class GraduateStudent extends Student implements Researcher {
    private static final long serialVersionUID = 1L;

    private final DegreeType degree;
    private Teacher supervisor;
    private String thesisTopic;
    private final List<ResearchPaper> publications;
    private final List<ResearchProject> projects;

    public GraduateStudent(String id, String firstName, String lastName, String password,
                           Language language, int yearOfStudy, String major, DegreeType degree) {
        super(id, firstName, lastName, password, language, yearOfStudy, major);
        this.degree = degree;
        this.publications = new ArrayList<>();
        this.projects = new ArrayList<>();
    }

    @Override
    public UserRole getRole() {
        return UserRole.GRADUATE_STUDENT;
    }

    public void setSupervisor(Teacher teacher) throws SupervisorRequirementException {
        teacher.validateSupervisorQualification();
        this.supervisor = teacher;
    }

    public Teacher getSupervisor() {
        return supervisor;
    }

    public void setThesisTopic(String topic) {
        this.thesisTopic = topic;
    }

    public String getThesisTopic() {
        return thesisTopic;
    }

    public void defendThesis() {
        if (supervisor == null) {
            System.out.println("[Warning] No supervisor assigned for " + getFullName());
            return;
        }
        System.out.printf("%s is defending thesis: '%s' under supervisor %s%n",
                getFullName(), thesisTopic != null ? thesisTopic : "(no topic set)",
                supervisor.getFullName());
    }

    @Override
    public int calculateHIndex() {
        List<Integer> cits = publications.stream()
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
        if (publications.isEmpty()) {
            System.out.println("  No papers.");
            return;
        }
        publications.stream().sorted(comparator)
                .forEach(p -> System.out.println("  " + p.getCitation(Format.PLAIN_TEXT)));
    }

    @Override
    public List<ResearchProject> getProjects() {
        return Collections.unmodifiableList(projects);
    }

    @Override
    public List<ResearchPaper> getPapers() {
        return Collections.unmodifiableList(publications);
    }

    @Override
    public void addPaper(ResearchPaper paper) {
        if (!publications.contains(paper)) publications.add(paper);
    }

    @Override
    public void addToProject(ResearchProject project) {
        if (!projects.contains(project)) projects.add(project);
    }

    @Override
    public void joinProject(ResearchProject project) throws NonResearcherException {
        project.addParticipant(this);
    }

    public DegreeType getDegree() {
        return degree;
    }

    @Override
    public String getInfo() {
        return String.format(
                "GradStudent{%s, degree=%s, supervisor=%s, papers=%d, h-index=%d}",
                getFullName(), degree,
                supervisor != null ? supervisor.getFullName() : "none",
                publications.size(), calculateHIndex());
    }

    @Override
    public String toString() {
        return super.toString() + " | Degree: " + degree;
    }
}