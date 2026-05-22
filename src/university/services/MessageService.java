package university.services;

import university.communication.Message;
import university.models.users.User;
import university.patterns.singleton.Logger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class MessageService {

    private static MessageService instance;
    private final List<Message> allMessages;

    private MessageService() {
        allMessages = new ArrayList<>();
    }

    public static MessageService getInstance() {
        if (instance == null) instance = new MessageService();
        return instance;
    }

    public void sendMessage(User sender, User receiver, String content) {
        Message msg = new Message(sender, receiver, content);
        allMessages.add(msg);
        receiver.receiveMessage(msg);
        Logger.getInstance().log(sender.getId(),
                "Sent message to " + receiver.getFullName() + ": " + content);
        System.out.println("[Message sent] " + sender.getFullName() + " -> " + receiver.getFullName());
    }

    public List<Message> getInbox(User user) {
        return allMessages.stream()
                .filter(m -> m.getReceiver().equals(user))
                .collect(Collectors.toList());
    }

    public List<Message> getSent(User user) {
        return allMessages.stream()
                .filter(m -> m.getSender().equals(user))
                .collect(Collectors.toList());
    }

    public List<Message> getUnread(User user) {
        return getInbox(user).stream()
                .filter(m -> !m.isRead())
                .collect(Collectors.toList());
    }

    public void markAllRead(User user) {
        getUnread(user).forEach(Message::markAsRead);
    }

    public void printInbox(User user) {
        List<Message> inbox = getInbox(user);
        System.out.println("=== Inbox for " + user.getFullName() + " (" + inbox.size() + " messages) ===");
        if (inbox.isEmpty()) {
            System.out.println("  No messages.");
            return;
        }
        inbox.forEach(m -> {
            System.out.printf("  [%s] From %-20s %s%n  ↳ %s%n",
                    m.getDate(), m.getSender().getFullName(),
                    m.isRead() ? "" : "[UNREAD]", m.getContent());
            m.markAsRead();
        });
    }

    public List<Message> getAllMessages() {
        return Collections.unmodifiableList(allMessages);
    }
}