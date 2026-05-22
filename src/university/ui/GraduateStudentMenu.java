package university.ui;

import university.models.research.ResearchPaper;
import university.models.research.ResearchProject;
import university.models.users.GraduateStudent;
import university.patterns.observer.NewsPublisher;
import university.patterns.singleton.Database;
import university.services.NotificationService;
import university.services.ResearchService;
import java.time.LocalDate;
import java.util.List;

public class GraduateStudentMenu extends StudentMenu {

    private final GraduateStudent gs;
    private final ResearchService resSvc = ResearchService.getInstance();
    private final NotificationService notifSvc = NotificationService.getInstance();

    public GraduateStudentMenu(GraduateStudent gs) {
        super(gs);
        this.gs = gs;
    }

    @Override
    public void show() {
        while (true) {
            printHeader("GRAD STUDENT  —  " + gs.getFullName() + "  [" + gs.getDegree() + "]");
            printOption(1, "View available courses");
            printOption(2, "Register for a course");
            printOption(3, "Drop a course");
            printOption(4, "My courses & marks");
            printOption(5, "View transcript");
            printOption(6, "Rate a teacher");
            printSeparator();
            printOption(7, "My research papers");
            printOption(8, "Publish a paper");
            printOption(9, "My research projects");
            printOption(10, "Subscribe / unsubscribe journal");
            printOption(11, "Thesis info");
            printSeparator();
            printOption(12, "Send message");
            printOption(13, "Inbox");
            printOption(14, "Notifications");
            printOption(0, "Logout");
            printSeparator();

            switch (readChoice(0, 14)) {
                case 1 -> viewAvailableCourses();
                case 2 -> registerCourse();
                case 3 -> dropCourse();
                case 4 -> viewMyCoursesAndMarks();
                case 5 -> viewTranscript();
                case 6 -> rateTeacher();
                case 7 -> viewPapers();
                case 8 -> publishPaper();
                case 9 -> viewProjects();
                case 10 -> manageJournalSubscription();
                case 11 -> thesisInfo();
                case 12 -> sendMsg();
                case 13 -> viewInbox();
                case 14 -> viewNotifications();
                case 0 -> {
                    auth.logout();
                    return;
                }
            }
        }
    }

    private void viewPapers() {
        printHeader("MY RESEARCH PAPERS");
        List<ResearchPaper> papers = gs.getPapers();
        if (papers.isEmpty()) {
            printInfo("No papers yet.");
            pause();
            return;
        }
        papers.forEach(p -> System.out.println("  " + p));
        System.out.printf("%n  H-Index: %d%n", gs.calculateHIndex());
        pause();
    }

    private void publishPaper() {
        printHeader("PUBLISH A PAPER");
        String title = readString("Title");
        String journal = readString("Journal name");
        int pages = (int) readDouble("Pages", 1, 500);
        String doi = readString("DOI");

        ResearchPaper paper = new ResearchPaper(title, journal, pages, LocalDate.now(), doi);
        paper.addAuthor(gs);

        List<NewsPublisher> journals = notifSvc.getJournals();
        NewsPublisher publisher = null;
        if (!journals.isEmpty()) {
            printInfo("Select a journal publisher, or 0 for standalone:");
            for (int i = 0; i < journals.size(); i++)
                System.out.printf("  [%d] %s%n", i + 1, journals.get(i).getJournalName());
            int choice = readChoice(0, journals.size());
            if (choice > 0) publisher = journals.get(choice - 1);
        }

        resSvc.publishPaper(gs, paper, publisher);
        printSuccess("Paper published: " + title);
        pause();
    }

    private void viewProjects() {
        printHeader("RESEARCH PROJECTS");
        List<ResearchProject> projects = gs.getProjects();
        if (projects.isEmpty()) {
            printInfo("No projects assigned.");
            pause();
            return;
        }
        projects.forEach(p -> System.out.println("  " + p));
        pause();
    }

    private void manageJournalSubscription() {
        printHeader("JOURNAL SUBSCRIPTIONS");
        List<NewsPublisher> all = notifSvc.getJournals();
        if (all.isEmpty()) {
            printInfo("No journals available.");
            pause();
            return;
        }

        System.out.println("  Currently subscribed:");
        if (gs.getSubscriptions().isEmpty()) System.out.println("    (none)");
        else gs.getSubscriptions().forEach(j -> System.out.println("    • " + j.getJournalName()));
        printSeparator();

        for (int i = 0; i < all.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, all.get(i).getJournalName());
        printOption(0, "Back");

        int choice = readChoice(0, all.size());
        if (choice == 0) return;

        NewsPublisher selected = all.get(choice - 1);
        boolean alreadySub = gs.getSubscriptions().contains(selected);
        if (alreadySub) {
            gs.unsubscribe(selected);
            printSuccess("Unsubscribed from " + selected.getJournalName());
        } else {
            gs.subscribe(selected);
            printSuccess("Subscribed to " + selected.getJournalName());
        }
        pause();
    }

    private void thesisInfo() {
        printHeader("THESIS INFO");
        printInfo("Degree      : " + gs.getDegree());
        printInfo("Supervisor  : " + (gs.getSupervisor() != null
                ? gs.getSupervisor().getFullName() : "Not assigned"));
        printInfo("Thesis topic: " + (gs.getThesisTopic() != null
                ? gs.getThesisTopic() : "Not set"));
        printInfo("H-Index     : " + gs.calculateHIndex());
        pause();
    }

    private void sendMsg() {
        printHeader("SEND MESSAGE");
        String login = readString("Receiver login");
        var receiver = Database.getInstance().findUserByLogin(login);
        if (receiver == null) {
            printError("User not found.");
            pause();
            return;
        }
        String content = readString("Message");
        ms.sendMessage(gs, receiver, content);
        printSuccess("Message sent.");
        pause();
    }

    private void viewInbox() {
        printHeader("INBOX");
        ms.printInbox(gs);
        pause();
    }

    private void viewNotifications() {
        printHeader("NOTIFICATIONS");
        gs.viewNotifications();
        pause();
    }
}