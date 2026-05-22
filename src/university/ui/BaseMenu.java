package university.ui;

import university.utils.I18n;
import university.utils.InputValidator;
import java.util.Scanner;

public abstract class BaseMenu {

    protected final Scanner sc = InputValidator.getScanner();

    protected void printHeader(String title) {
        int width = 54;
        String line = "═".repeat(width);
        System.out.println("\n╔" + line + "╗");
        int pad = (width - title.length()) / 2;
        System.out.printf("║%s%s%s║%n",
                " ".repeat(pad), title, " ".repeat(width - pad - title.length()));
        System.out.println("╚" + line + "╝");
    }

    protected void printSeparator() {
        System.out.println("  " + "─".repeat(50));
    }

    protected void printOption(int n, String label) {
        System.out.printf("  [%d] %s%n", n, label);
    }

    protected void printOption(String key, String label) {
        System.out.printf("  [%s] %s%n", key, label);
    }

    protected void printSuccess(String msg) {
        System.out.println("  ✔  " + msg);
    }

    protected void printError(String msg) {
        System.out.println("  ✘  " + msg);
    }

    protected void printInfo(String msg) {
        System.out.println("  •  " + msg);
    }

    protected void pause() {
        String msg = switch (I18n.getLanguage()) {
            case RU -> "  Нажмите ENTER для продолжения...";
            case KZ -> "  Жалғастыру үшін ENTER басыңыз...";
            default -> "  Press ENTER to continue...";
        };
        System.out.print("\n" + msg);
        sc.nextLine();
    }

    protected int readChoice(int min, int max) {
        return InputValidator.readInt("  Choice", min, max);
    }

    protected String readString(String prompt) {
        return InputValidator.readString("  " + prompt);
    }

    protected double readDouble(String prompt, double min, double max) {
        return InputValidator.readDouble("  " + prompt, min, max);
    }

    protected boolean readYesNo(String prompt) {
        return InputValidator.readYesNo("  " + prompt);
    }

    public abstract void show();
}