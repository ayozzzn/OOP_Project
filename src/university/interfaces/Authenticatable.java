package university.interfaces;

public interface Authenticatable {

    boolean checkPassword(String password);

    String getLogin();
}