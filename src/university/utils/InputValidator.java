package university.utils;

import java.util.Scanner;

public class InputValidator {

    private static final Scanner sc = new Scanner(System.in);

    private InputValidator() {}

    public static String readString(String prompt) {
        System.out.print(prompt + " ");
        String line = sc.nextLine().trim();
        while (line.isEmpty()) {
            System.out.print("Input cannot be empty. " + prompt + " ");
            line = sc.nextLine().trim();
        }
        return line;
    }

    public static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " [" + min + "-" + max + "]: ");
            String line = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                System.out.println("  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Not a valid number.");
            }
        }
    }

    public static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt + " [" + min + "-" + max + "]: ");
            String line = sc.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (val >= min && val <= max) return val;
                System.out.println("  Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Not a valid number.");
            }
        }
    }

    public static boolean readYesNo(String prompt) {
        System.out.print(prompt + " (y/n): ");
        String line = sc.nextLine().trim().toLowerCase();
        return line.equals("y") || line.equals("yes");
    }

    public static String readLine(String prompt) {
        System.out.print(prompt + " ");
        return sc.nextLine();
    }

    public static Scanner getScanner() {
        return sc;
    }
}