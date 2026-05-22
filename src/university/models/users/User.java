package university.models.users;

import university.communication.Message;
import university.enums.Language;
import university.enums.UserRole;
import university.interfaces.Authenticatable;
import university.interfaces.Messageable;
import university.interfaces.Notifiable;
import university.interfaces.Subscribable;
import university.patterns.observer.NewsPublisher;
import university.patterns.observer.Observer;
import java.io.Serializable;
import java.util.*;

public abstract class User implements Serializable, Observer, Authenticatable, Messageable, Notifiable, Subscribable {

    private static final long serialVersionUID = 1L;

    protected final String id;
    protected String firstName;
    protected String lastName;
    protected String password;
    protected Language language;
    protected final UserRole role;
    protected String login;
    protected final List<Message> inbox;
    protected final List<String> notifications;
    protected final List<NewsPublisher> subscriptions;

    protected User(String id, String firstName, String lastName,
                   String password, Language language, UserRole role) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.firstName = Objects.requireNonNull(firstName, "firstName must not be null");
        this.lastName = Objects.requireNonNull(lastName, "lastName must not be null");
        this.password = Objects.requireNonNull(password, "password must not be null");
        this.language = language != null ? language : Language.EN;
        this.role = Objects.requireNonNull(role, "role must not be null");
        this.login = id;
        this.inbox = new ArrayList<>();
        this.notifications = new ArrayList<>();
        this.subscriptions = new ArrayList<>();
    }

    @Override
    public boolean checkPassword(String password) {
        return this.password != null && this.password.equals(password);
    }

    @Override
    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = Objects.requireNonNull(login, "login must not be null");
    }

    public void setPassword(String newPassword) {
        this.password = Objects.requireNonNull(newPassword, "password must not be null");
    }

    @Override
    public void sendMessage(User receiver, String content) {
        Message msg = new Message(this, receiver, content);
        receiver.receiveMessage(msg);
    }

    @Override
    public void receiveMessage(Message msg) {
        inbox.add(msg);
    }

    @Override
    public List<Message> getInbox() {
        return Collections.unmodifiableList(inbox);
    }

    public void viewMessages() {
        if (inbox.isEmpty()) {
            System.out.println("Inbox is empty.");
            return;
        }
        System.out.println("=== Inbox of " + getFullName() + " ===");
        inbox.forEach(m -> {
            System.out.println(m);
            m.markAsRead();
        });
    }

    @Override
    public void receiveNotification(String message) {
        notifications.add(message);
    }

    @Override
    public void viewNotifications() {
        if (notifications.isEmpty()) {
            System.out.println("No notifications.");
            return;
        }
        System.out.println("=== Notifications for " + getFullName() + " ===");
        notifications.forEach(n -> System.out.println("  • " + n));
    }

    @Override
    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    @Override
    public void update(String message) {
        receiveNotification(message);
        System.out.println("[Notification -> " + getFullName() + "] " + message);
    }

    @Override
    public String getObserverId() {
        return id;
    }

    @Override
    public void subscribe(NewsPublisher journal) {
        if (!subscriptions.contains(journal)) {
            subscriptions.add(journal);
            journal.subscribe(this);
        }
    }

    @Override
    public void unsubscribe(NewsPublisher journal) {
        if (subscriptions.remove(journal)) {
            journal.unsubscribe(this);
        }
    }

    public List<NewsPublisher> getSubscriptions() {
        return Collections.unmodifiableList(subscriptions);
    }

    @Deprecated
    public boolean login(String password) {
        return checkPassword(password);
    }

    public void logout() {
        System.out.println(getFullName() + " logged out.");
    }

    public abstract String getInfo();

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String n) {
        this.firstName = Objects.requireNonNull(n);
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String n) {
        this.lastName = Objects.requireNonNull(n);
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language l) {
        this.language = l != null ? l : Language.EN;
    }

    public UserRole getRole() {
        return role;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        return Objects.equals(id, ((User) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("User{id='%s', name='%s', role=%s}", id, getFullName(), role);
    }
}