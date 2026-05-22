package university.patterns.observer;

import university.communication.News;
import university.models.research.ResearchPaper;
import university.models.users.User;
import university.patterns.singleton.Database;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NewsPublisher implements Subject {

    private final String journalName;
    private final List<Observer> subscribers;
    private final List<ResearchPaper> publishedPapers;
    private final List<String> notifications;

    public NewsPublisher(String journalName) {
        this.journalName = journalName;
        this.subscribers = new ArrayList<>();
        this.publishedPapers = new ArrayList<>();
        this.notifications = new ArrayList<>();
    }

    @Override
    public void subscribe(Observer observer) {
        if (!subscribers.contains(observer)) {
            subscribers.add(observer);
            System.out.println("[Journal] " + observer.getObserverId() + " subscribed to \"" + journalName + "\"");
        }
    }

    @Override
    public void unsubscribe(Observer observer) {
        subscribers.remove(observer);
        System.out.println("[Journal] " + observer.getObserverId() + " unsubscribed from \"" + journalName + "\"");
    }

    @Override
    public void notifyObservers(String message) {
        notifications.add(message);
        subscribers.forEach(s -> s.update("[" + journalName + "] " + message));
    }

    public void publishPaper(ResearchPaper paper) {
        publishedPapers.add(paper);
        Database.getInstance().addPaper(paper);

        String msg = "New paper published: \"" + paper.getTitle() + "\"";
        notifyObservers(msg);

        String authorStr = paper.getAuthors().isEmpty() ? "Unknown"
                : paper.getAuthors().get(0).toString();

        News news = new News(
                "New Research Paper: " + paper.getTitle(),
                authorStr + " published a new paper in " + journalName + ". DOI: " + paper.getDoi(),
                "Research",
                null
        );
        Database.getInstance().addNews(news);
    }

    public void broadcastNews(String title, String content, User author) {
        News news = new News(title, content, "General", author);
        Database.getInstance().addNews(news);
        notifyObservers(title + ": " + content);
    }

    public String getJournalName() {
        return journalName;
    }

    public List<Observer> getSubscribers() {
        return Collections.unmodifiableList(subscribers);
    }

    public List<ResearchPaper> getPublishedPapers() {
        return Collections.unmodifiableList(publishedPapers);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    @Override
    public String toString() {
        return String.format("Journal{\"%s\", subscribers=%d, papers=%d}",
                journalName, subscribers.size(), publishedPapers.size());
    }
}