package university.ui;

import university.communication.SupportRequest;
import university.enums.UrgencyLevel;
import university.models.users.TechSupportSpecialist;
import university.models.users.User;
import university.patterns.singleton.Database;
import university.services.AuthService;
import university.services.MessageService;
import java.util.List;

public class TechSupportMenu extends BaseMenu {

    private final TechSupportSpecialist tech;
    private final MessageService ms = MessageService.getInstance();
    private final AuthService auth = AuthService.getInstance();

    public TechSupportMenu(TechSupportSpecialist tech) {
        this.tech = tech;
    }

    @Override
    public void show() {
        while (true) {
            printHeader("TECH SUPPORT  —  " + tech.getFullName());
            printOption(1, "View new requests");
            printOption(2, "All my requests");
            printOption(3, "Accept a request");
            printOption(4, "Reject a request");
            printOption(5, "Mark request as done");
            printSeparator();
            printOption(6, "Create support request (on behalf of user)");
            printSeparator();
            printOption(7, "Send message");
            printOption(8, "Inbox");
            printOption(0, "Logout");
            printSeparator();

            switch (readChoice(0, 8)) {
                case 1 -> tech.viewNewRequests();
                case 2 -> listAllRequests();
                case 3 -> acceptRequest();
                case 4 -> rejectRequest();
                case 5 -> markDone();
                case 6 -> createRequest();
                case 7 -> sendMessage();
                case 8 -> viewInbox();
                case 0 -> {
                    auth.logout();
                    return;
                }
            }
            pause();
        }
    }

    private void listAllRequests() {
        printHeader("ALL REQUESTS");
        List<SupportRequest> reqs = tech.getRequests();
        if (reqs.isEmpty()) {
            printInfo("No requests assigned.");
            return;
        }
        for (int i = 0; i < reqs.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, reqs.get(i));
    }

    private void acceptRequest() {
        SupportRequest req = pickRequest("ACCEPT REQUEST");
        if (req == null) return;
        tech.acceptRequest(req);
    }

    private void rejectRequest() {
        SupportRequest req = pickRequest("REJECT REQUEST");
        if (req == null) return;
        String reason = readString("Rejection reason");
        tech.rejectRequest(req, reason);
    }

    private void markDone() {
        SupportRequest req = pickRequest("MARK AS DONE");
        if (req == null) return;
        tech.markDone(req);
    }

    private void createRequest() {
        printHeader("CREATE SUPPORT REQUEST");
        String login = readString("Requester login");
        User requester = Database.getInstance().findUserByLogin(login);
        if (requester == null) {
            printError("User not found.");
            return;
        }

        String desc = readString("Description");

        printOption(1, "LOW");
        printOption(2, "MEDIUM");
        printOption(3, "HIGH");
        UrgencyLevel urgency = switch (readChoice(1, 3)) {
            case 2 -> UrgencyLevel.MEDIUM;
            case 3 -> UrgencyLevel.HIGH;
            default -> UrgencyLevel.LOW;
        };

        SupportRequest req = new SupportRequest(desc, requester, urgency);
        tech.addRequest(req);
        printSuccess("Support request created.");
    }

    private void sendMessage() {
        printHeader("SEND MESSAGE");
        String login = readString("Receiver login");
        var receiver = Database.getInstance().findUserByLogin(login);
        if (receiver == null) {
            printError("User not found.");
            return;
        }
        String content = readString("Message");
        ms.sendMessage(tech, receiver, content);
        printSuccess("Message sent.");
    }

    private void viewInbox() {
        printHeader("INBOX");
        ms.printInbox(tech);
    }

    private SupportRequest pickRequest(String header) {
        printHeader(header);
        List<SupportRequest> reqs = tech.getRequests();
        if (reqs.isEmpty()) {
            printInfo("No requests.");
            return null;
        }
        for (int i = 0; i < reqs.size(); i++)
            System.out.printf("  [%d] %s%n", i + 1, reqs.get(i));
        int idx = readChoice(1, reqs.size()) - 1;
        return reqs.get(idx);
    }
}