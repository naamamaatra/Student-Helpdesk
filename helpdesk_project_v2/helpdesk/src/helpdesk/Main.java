package helpdesk;

import helpdesk.model.User;
import helpdesk.service.TicketService;
import helpdesk.service.UserService;
import helpdesk.ui.*;
import helpdesk.util.Console;

/**
 * Campus Online Help Desk — CLI Application
 *
 * Run:  javac -d out $(find src -name "*.java")
 *       java  -cp out helpdesk.Main
 *
 * Demo accounts (seeded automatically):
 *   admin    / admin123
 *   staff1   / staff123
 *   staff2   / staff123
 *   student1 / pass123
 *   student2 / pass123
 *   student3 / pass123
 */
public class Main {

    public static void main(String[] args) {
        Console.clearScreen();
        Console.banner();

        UserService   us = new UserService();
        TicketService ts = new TicketService();

        LoginScreen login = new LoginScreen(us);

        while (true) {
            User user = login.run();
            if (user == null) {
                Console.header("Thank you for using Campus Help Desk. Goodbye!");
                System.out.println();
                break;
            }

            switch (user.getRole()) {
                case STUDENT -> new StudentMenu(user, ts, us).show();
                case STAFF   -> new StaffMenu(user, ts, us).show();
                case ADMIN   -> new AdminMenu(user, ts, us).show();
            }
        }
    }
}
