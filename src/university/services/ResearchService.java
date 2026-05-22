package university.services;

import university.communication.News;
import university.enums.Format;
import university.exceptions.NonResearcherException;
import university.exceptions.SupervisorRequirementException;
import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import university.models.research.Researcher;
import university.models.users.GraduateStudent;
import university.models.users.Teacher;
import university.patterns.observer.NewsPublisher;
import university.patterns.singleton.Database;
import university.patterns.singleton.Logger;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ResearchService {

    private static ResearchService instance;

    private ResearchService() {}

    public static ResearchService getInstance() {
        if (instance == null) instance = new ResearchService();
        return instance;
    }

    public void publishPaper(Researcher researcher, ResearchPaper paper, NewsPublisher journal) {
        researcher.addPaper(paper);
        Database.getInstance().addPaper(paper);

        if (journal != null) {
            journal.publishPaper(paper);
        } else {
            News news = new News(
                    "New paper: " + paper.getTitle(),
                    "Published in " + paper.getJournal() + ". DOI: " + paper.getDoi(),
                    "Research",
                    null
            );
            Database.getInstance().addNews(news);
        }
        Logger.getInstance().log("SYSTEM", "Paper published: " + paper.getTitle());
        System.out.println("[Published] " + paper);
    }

    public void printAllPapersSortedBy(Comparator<ResearchPaper> comparator, String label) {
        System.out.println("=== All University Papers sorted by " + label + " ===");
        Database.getInstance().getAllPapers().stream()
                .sorted(comparator)
                .forEach(p -> System.out.println("  " + p));
    }

    public void printCitationFormats(ResearchPaper paper) {
        System.out.println("--- Plain Text ---");
        System.out.println(paper.getCitation(Format.PLAIN_TEXT));
        System.out.println("--- BibTeX ---");
        System.out.println(paper.getCitation(Format.BIBTEX));
    }

    public void createProject(ResearchProject project) {
        Database.getInstance().addProject(project);
        Logger.getInstance().log("SYSTEM", "Research project created: " + project.getTopic());
        System.out.println("[Project Created] " + project);
    }

    public void addToProject(Object candidate, ResearchProject project) {
        try {
            project.addParticipant(candidate);
            Logger.getInstance().log("SYSTEM",
                    candidate + " joined project: " + project.getTopic());
        } catch (NonResearcherException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    public void printTopCitedResearchers() {
        System.out.println("=== Top Cited Researchers (University-wide) ===");
        List<Researcher> researchers = getAllResearchers();
        if (researchers.isEmpty()) {
            System.out.println("  No researchers found.");
            return;
        }
        researchers.stream()
                .sorted(Comparator.comparingInt(Researcher::calculateHIndex).reversed())
                .limit(10)
                .forEach(r -> {
                    int h = r.calculateHIndex();
                    int totalCitations = r.getPapers().stream()
                            .mapToInt(ResearchPaper::getCitations).sum();
                    System.out.printf("  %-35s H-Index: %2d  Total Citations: %d%n",
                            r.toString(), h, totalCitations);
                });
    }

    public void generateTopCitedNewsAnnouncement() {
        getAllResearchers().stream()
                .max(Comparator.comparingInt(r ->
                        r.getPapers().stream().mapToInt(ResearchPaper::getCitations).sum()))
                .ifPresent(top -> {
                    News news = new News(
                            "Top Cited Researcher: " + top,
                            top + " is the most cited researcher this year!",
                            "Research",
                            null
                    );
                    Database.getInstance().addNews(news);
                    System.out.println("[Auto-News] Top cited researcher announced: " + top);
                });
    }

    public void assignSupervisor(GraduateStudent student, Teacher teacher) {
        try {
            student.setSupervisor(teacher);
            Logger.getInstance().log(teacher.getId(),
                    "Assigned as supervisor for " + student.getFullName());
            System.out.println("[Supervisor] " + teacher.getFullName()
                    + " -> " + student.getFullName());
        } catch (SupervisorRequirementException e) {
            System.out.println("[Error] " + e.getMessage());
        }
    }

    private List<Researcher> getAllResearchers() {
        return Database.getInstance().getUsers().stream()
                .filter(u -> u instanceof Researcher)
                .map(u -> (Researcher) u)
                .collect(Collectors.toList());
    }

    public void printResearcherPapers(Researcher researcher, Comparator<ResearchPaper> comparator) {
        researcher.printPapers(comparator);
    }
}