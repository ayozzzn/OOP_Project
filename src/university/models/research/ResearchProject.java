package university.models.research;

import university.exceptions.NonResearcherException;
import university.models.users.User;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ResearchProject implements Serializable {
    private static final long serialVersionUID = 1L;
    private static int idCounter = 1;
    
    private final String id;
    private String topic;
    private String description;
    private final List<Researcher> participants;
    private final List<ResearchPaper> papers;
    private boolean active;

    public ResearchProject(String topic, String description) {
        this.id = "RP-" + String.format("%04d", idCounter++);
        this.topic = topic;
        this.description = description;
        this.participants = new ArrayList<>();
        this.papers = new ArrayList<>();
        this.active = true;
    }

    public void addParticipant(Object candidate) throws NonResearcherException {
        if (!(candidate instanceof Researcher)) {
            String name = (candidate instanceof User) ? ((User) candidate).getFullName() : candidate.toString();
            throw new NonResearcherException(name);
        }
        Researcher researcher = (Researcher) candidate;
        if (!participants.contains(researcher)) {
            participants.add(researcher);
            researcher.addToProject(this);
        }
    }

    public void addPaper(ResearchPaper paper) { papers.add(paper); }
    public void close() { this.active = false; }
    public int getTotalCitations() { return papers.stream().mapToInt(ResearchPaper::getCitations).sum(); }
    
    public String getId() { return id; }
    public String getTopic() { return topic; }
    public String getDescription() { return description; }
    public List<Researcher> getParticipants() { return List.copyOf(participants); }
    public List<ResearchPaper> getPapers() { return List.copyOf(papers); }
    public boolean isActive() { return active; }
    
    @Override
    public String toString() {
        return String.format("[%s] \"%s\" | Participants: %d | Papers: %d", id, topic, participants.size(), papers.size());
    }
}