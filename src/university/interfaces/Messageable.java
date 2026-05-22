package university.interfaces;

import university.communication.Message;
import university.models.users.User;
import java.util.List;

public interface Messageable {

    void receiveMessage(Message message);

    List<Message> getInbox();

    void sendMessage(User receiver, String content);
}