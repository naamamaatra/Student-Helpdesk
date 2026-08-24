package helpdesk.util;

import java.util.Scanner;

public class Console {

    private static final Scanner sc = new Scanner(System.in);

    public static final String RESET  = "\033[0m";
    public static final String BOLD   = "\033[1m";
    public static final String CYAN   = "\033[36m";
    public static final String GREEN  = "\033[32m";
    public static final String YELLOW = "\033[33m";
    public static final String RED    = "\033[31m";
    public static final String BLUE   = "\033[34m";
    public static final String PURPLE = "\033[35m";

    public static void header(String text) {
        String line = "=".repeat(60);
        System.out.println(CYAN + BOLD);
        System.out.println("+" + line + "+");
        System.out.printf( "|  %-58s|%n", text);
        System.out.println("+" + line + "+" + RESET);
    }

    public static void section(String text) {
        System.out.println(BLUE + BOLD + "\n-- " + text + " " +
                "-".repeat(Math.max(0, 54 - text.length())) + RESET);
    }

    public static void success(String text) {
        System.out.println(GREEN  + "  [OK]  " + text + RESET);
    }

    public static void error(String text) {
        System.out.println(RED    + "  [ERR] " + text + RESET);
    }

    public static void warn(String text) {
        System.out.println(YELLOW + "  [!]   " + text + RESET);
    }

    public static void info(String text) {
        System.out.println(BLUE   + "  [i]   " + text + RESET);
    }

    public static void divider() {
        System.out.println("  " + "-".repeat(58));
    }

    public static String prompt(String label) {
        System.out.print(BOLD + "  >> " + label + ": " + RESET);
        return sc.nextLine().trim();
    }

    public static int promptInt(String label) {
        while (true) {
            String s = prompt(label);
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { error("Please enter a valid number."); }
        }
    }

    public static int menu(String[] options) {
        for (int i = 0; i < options.length; i++)
            System.out.printf("  %s[%d]%s %s%n", BOLD, i + 1, RESET, options[i]);
        System.out.println();
        int choice;
        while (true) {
            choice = promptInt("Choose option");
            if (choice >= 1 && choice <= options.length) return choice;
            error("Invalid choice. Pick 1-" + options.length);
        }
    }

    public static <T extends Enum<T>> T pickEnum(Class<T> enumClass, String label) {
        T[] vals = enumClass.getEnumConstants();
        System.out.println(BOLD + "  " + label + RESET);
        for (int i = 0; i < vals.length; i++)
            System.out.printf("  %s[%d]%s %s%n", BOLD, i + 1, RESET, vals[i]);
        System.out.println();
        while (true) {
            int c = promptInt("Choice");
            if (c >= 1 && c <= vals.length) return vals[c - 1];
            error("Invalid choice.");
        }
    }

    public static void pause() {
        prompt("Press ENTER to continue");
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void banner() {
        System.out.println(CYAN + BOLD);
        System.out.println("  ================================================");
        System.out.println("       CAMPUS ONLINE HELP DESK SYSTEM");
        System.out.println("       Powered by Java Collections");
        System.out.println("  ================================================");
        System.out.println(RESET);
    }
}
