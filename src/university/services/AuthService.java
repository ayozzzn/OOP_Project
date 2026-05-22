package university.services;

import university.exceptions.AuthenticationException;
import university.models.users.User;
import university.patterns.singleton.Database;
import university.patterns.singleton.Logger;

public class AuthService {

    private static AuthService instance;
    private User currentUser;

    private AuthService() {}

    public static AuthService getInstance() {
        if (instance == null) instance = new AuthService();
        return instance;
    }

    public User login(String login, String password) throws AuthenticationException {
        User user = Database.getInstance().findUserByLogin(login);
        if (user == null || !user.checkPassword(password)) {
            Logger.getInstance().log("SYSTEM", "Failed login attempt for: " + login);
            throw new AuthenticationException(login);
        }
        currentUser = user;
        Logger.getInstance().log(user.getId(), "Logged in");
        System.out.println("Welcome, " + user.getFullName() + "! [" + user.getRole() + "]");
        return user;
    }

    public void logout() {
        if (currentUser != null) {
            Logger.getInstance().log(currentUser.getId(), "Logged out");
            System.out.println("Goodbye, " + currentUser.getFullName() + "!");
            currentUser = null;
        }
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}