package university.services;

import university.models.users.User;
import university.patterns.observer.NewsPublisher;
import university.patterns.observer.Observer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationService {

    private static NotificationService instance;
    private final List<NewsPublisher> journals;

    private NotificationService() {
        journals = new ArrayList<>();
    }

    public static NotificationService getInstance() {
        if (instance == null) instance = new NotificationService();
        return instance;
    }

    public NewsPublisher createJournal(String name) {
        NewsPublisher journal = new NewsPublisher(name);
        journals.add(journal);
        System.out.println("[Journal Created] " + name);
        return journal;
    }

    public NewsPublisher findJournal(String name) {
        return journals.stream()
                .filter(j -> j.getJournalName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    public void subscribe(User user, String journalName) {
        if (!(user instanceof Observer)) {
            System.out.println(user.getFullName() + " cannot subscribe (not an Observer).");
            return;
        }
        NewsPublisher journal = findJournal(journalName);
        if (journal == null) {
            System.out.println("Journal not found: " + journalName);
            return;
        }
        journal.subscribe((Observer) user);
    }

    public void unsubscribe(User user, String journalName) {
        if (!(user instanceof Observer)) return;
        NewsPublisher journal = findJournal(journalName);
        if (journal == null) return;
        journal.unsubscribe((Observer) user);
    }

    public void broadcastToAll(String message) {
        journals.forEach(j -> j.notifyObservers(message));
    }

    public List<NewsPublisher> getJournals() {
        return Collections.unmodifiableList(journals);
    }

    public void printJournals() {
        System.out.println("=== University Journals ===");
        journals.forEach(j -> System.out.println("  " + j));
    }
}