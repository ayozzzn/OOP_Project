package university.communication;

import university.enums.UrgencyLevel;
import university.models.users.User;
import java.io.Serializable;
import java.time.LocalDate;

public class WorkMessage implements Serializable {

    private static final long serialVersionUID = 1L;
    private static int idCounter = 1;

    private final String id;
    private final User sender;
    private final User receiver;
    private final String subject;
    private final String body;
    private final UrgencyLevel urgency;
    private final LocalDate date;
    private boolean acknowledged;
    private String acknowledgementNote;

    public WorkMessage(User sender, User receiver, String subject,
                       String body, UrgencyLevel urgency) {
        this.id = "WM-" + String.format("%04d", idCounter++);
        this.sender = sender;
        this.receiver = receiver;
        this.subject = subject;
        this.body = body;
        this.urgency = urgency;
        this.date = LocalDate.now();
        this.acknowledged = false;
    }

    public void acknowledge(String note) {
        this.acknowledged = true;
        this.acknowledgementNote = note;
        System.out.printf("[WorkMessage] %s acknowledged WM %s: \"%s\"%n",
                receiver.getFullName(), id, subject);
    }

    public String getId() {
        return id;
    }

    public User getSender() {
        return sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public String getSubject() {
        return subject;
    }

    public String getBody() {
        return body;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public String getAcknowledgementNote() {
        return acknowledgementNote;
    }

    @Override
    public String toString() {
        return String.format(
                "WorkMessage{%s | [%s] \"%s\" from %s to %s | ack=%b}",
                id, urgency, subject,
                sender.getFullName(), receiver.getFullName(), acknowledged);
    }
}