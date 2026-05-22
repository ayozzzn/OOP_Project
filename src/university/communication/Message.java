package university.communication;

import university.models.users.User;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static int idCounter = 1;

    private final String id;
    private final User sender;
    private final User receiver;
    private final String content;
    private final LocalDateTime date;
    private boolean read;

    public Message(User sender, User receiver, String content) {
        this.id       = "MSG-" + String.format("%04d", idCounter++);
        this.sender   = sender;
        this.receiver = receiver;
        this.content  = content;
        this.date     = LocalDateTime.now();
        this.read     = false;
    }

    public void markAsRead() { this.read = true; }

    public String getId()       { return id; }
    public User getSender()     { return sender; }
    public User getReceiver()   { return receiver; }
    public String getContent()  { return content; }
    public LocalDateTime getDate() { return date; }
    public boolean isRead()     { return read; }

    @Override
    public String toString() {
        return String.format("[%s] From: %-20s %s | %s",
                date.format(FMT), sender.getFullName(),
                read ? "   " : "[!]", content);
    }
}