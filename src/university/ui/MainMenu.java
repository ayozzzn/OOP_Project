package university.ui;

import university.enums.Language;
import university.exceptions.AuthenticationException;
import university.models.users.*;
import university.services.AuthService;
import university.utils.I18n;

public class MainMenu extends BaseMenu {

    private final AuthService auth = AuthService.getInstance();

    @Override
    public void show() {
        while (true) {
            printHeader("UNIVERSITY INFORMATION SYSTEM");
            printOption(1, "Login");
            printOption(2, "Change language / Сменить язык / Тілді өзгерту  [current: " + I18n.getLanguage() + "]");
            printOption(0, "Exit");
            printSeparator();

            int choice = readChoice(0, 2);
            switch (choice) {
                case 0 -> {
                    printInfo(I18n.t("goodbye"));
                    System.exit(0);
                }
                case 1 -> doLogin();
                case 2 -> changeLanguage();
            }
        }
    }

    private void changeLanguage() {
        printHeader("LANGUAGE / ЯЗЫК / ТІЛ");
        printOption(1, "English");
        printOption(2, "Русский");
        printOption(3, "Қазақша");
        printSeparator();

        int choice = readChoice(1, 3);
        switch (choice) {
            case 1 -> {
                I18n.setLanguage(Language.EN);
                printSuccess("Language set to English.");
            }
            case 2 -> {
                I18n.setLanguage(Language.RU);
                printSuccess("Язык изменён на русский.");
            }
            case 3 -> {
                I18n.setLanguage(Language.KZ);
                printSuccess("Тіл қазақшаға өзгертілді.");
            }
        }
        pause();
    }

    private void doLogin() {
        printHeader("LOGIN");

        String login = readString(I18n.t("login.prompt"));
        String password = readString(I18n.t("password.prompt"));

        try {
            User user = auth.login(login, password);
            System.out.println("  " + I18n.t("welcome") + ", " + user.getFullName() + "!");
            routeToMenu(user);
        } catch (AuthenticationException e) {
            printError(I18n.t("auth.failed"));
            pause();
        }
    }

    private void routeToMenu(User user) {
        switch (user.getRole()) {
            case GRADUATE_STUDENT -> new GraduateStudentMenu((GraduateStudent) user).show();
            case STUDENT          -> new StudentMenu((Student) user).show();
            case TEACHER          -> new TeacherMenu((Teacher) user).show();
            case MANAGER          -> new ManagerMenu((Manager) user).show();
            case ADMIN            -> new AdminMenu((Admin) user).show();
            case TECH_SUPPORT     -> new TechSupportMenu((TechSupportSpecialist) user).show();
            default               -> printError("No menu available for role: " + user.getRole());
        }
    }
}