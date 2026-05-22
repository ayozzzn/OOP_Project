package university.interfaces;

import java.util.List;

public interface Notifiable {

    void receiveNotification(String message);

    void viewNotifications();

    List<String> getNotifications();
}