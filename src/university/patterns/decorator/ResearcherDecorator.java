package university.patterns.decorator;

import university.enums.Format;
import university.exceptions.NonResearcherException;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import university.models.research.Researcher;
import university.models.users.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ResearcherDecorator extends User implements Researcher {
    private static final long serialVersionUID = 1L;

    private final User wrappedUser;
    private final List<ResearchPaper> papers;
    private final List<ResearchProject> projects;

    public ResearcherDecorator(User wrappedUser) {
        super(wrappedUser.getId(),
              wrappedUser.getFirstName(),
              wrappedUser.getLastName(),
              wrappedUser.getPassword(),
              wrappedUser.getLanguage(),
              wrappedUser.getRole());
        this.wrappedUser = wrappedUser;
        this.papers = new ArrayList<>();
        this.projects = new ArrayList<>();
    }

    @Override
    public int calculateHIndex() {
        List<Integer> citations = papers.stream()
                .map(ResearchPaper::getCitations)
                .sorted(Comparator.reverseOrder())
                .toList();
        int h = 0;
        for (int i = 0; i < citations.size(); i++) {
            if (citations.get(i) >= i + 1) h = i + 1;
            else break;
        }
        return h;
    }

    @Override
    public void printPapers(Comparator<ResearchPaper> comparator) {
        System.out.println("=== Papers by " + getFullName() + " ===");
        papers.stream()
              .sorted(comparator)
              .forEach(p -> System.out.println(p.getCitation(Format.PLAIN_TEXT)));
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
        papers.add(paper);
    }

    @Override
    public void addToProject(ResearchProject project) {
        if (!projects.contains(project)) projects.add(project);
    }

    @Override
    public void joinProject(ResearchProject project) throws NonResearcherException {
        project.addParticipant(this);
    }

    public User getWrappedUser() {
        return wrappedUser;
    }

    @Override
    public String getInfo() {
        return String.format("ResearcherDecorator{base=%s, papers=%d, h-index=%d}",
                wrappedUser.getInfo(), papers.size(), calculateHIndex());
    }

    @Override
    public String toString() {
        return wrappedUser.getFullName() + " [Researcher, h=" + calculateHIndex() + "]";
    }
}