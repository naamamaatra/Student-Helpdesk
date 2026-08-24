package helpdesk.ui;

import helpdesk.model.Ticket;
import helpdesk.model.Ticket.*;
import helpdesk.model.User;
import helpdesk.service.TicketService;
import helpdesk.service.UserService;
import helpdesk.util.Console;

import java.util.List;

public class StudentMenu {

    private final User          user;
    private final TicketService ts;
    private final UserService   us;

    public StudentMenu(User user, TicketService ts, UserService us) {
        this.user = user;
        this.ts   = ts;
        this.us   = us;
    }

    public void show() {
        while (true) {
            Console.header("STUDENT PORTAL  |  " + user.getFullName());
            int choice = Console.menu(new String[]{
                "Raise a New Ticket",
                "View My Tickets",
                "View Ticket Details & Comments",
                "Add Comment to Ticket",
                "Search Tickets by Keyword",
                "Change Password",
                "Logout"
            });

            switch (choice) {
                case 1 -> raiseTicket();
                case 2 -> listMyTickets();
                case 3 -> viewTicket();
                case 4 -> addComment();
                case 5 -> searchTickets();
                case 6 -> changePassword();
                case 7 -> { Console.success("Logged out. Goodbye, " + user.getFullName() + "!"); return; }
            }
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────────
    private void raiseTicket() {
        Console.section("Raise New Ticket");
        String title = Console.prompt("Title (short description)");
        if (title.isEmpty()) { Console.error("Title cannot be empty."); return; }

        String desc = Console.prompt("Detailed description");
        Priority priority = Console.pickEnum(Priority.class, "Select Priority:");
        Category category = Console.pickEnum(Category.class, "Select Category:");

        Ticket t = ts.raise(title, desc, user.getUsername(), priority, category);
        Console.success("Ticket #" + t.getTicketId() + " raised successfully!");
        Console.pause();
    }

    private void listMyTickets() {
        Console.section("My Tickets");
        List<Ticket> list = ts.myTickets(user.getUsername());
        if (list.isEmpty()) { Console.info("You have no tickets yet."); }
        else {
            printHeader();
            list.forEach(t -> System.out.println(t.toSummary()));
        }
        Console.pause();
    }

    private void viewTicket() {
        Console.section("View Ticket Details");
        int id = Console.promptInt("Enter Ticket ID");
        Ticket t = ts.getById(id);
        if (t == null || !t.getRaisedBy().equals(user.getUsername())) {
            Console.error("Ticket not found or access denied."); Console.pause(); return;
        }
        System.out.println("\n" + t);
        if (t.getComments().isEmpty()) {
            Console.info("No comments yet.");
        } else {
            Console.section("Comments");
            t.getComments().forEach(System.out::println);
        }
        Console.pause();
    }

    private void addComment() {
        Console.section("Add Comment");
        int id = Console.promptInt("Ticket ID");
        Ticket t = ts.getById(id);
        if (t == null || !t.getRaisedBy().equals(user.getUsername())) {
            Console.error("Ticket not found or access denied."); Console.pause(); return;
        }
        String text = Console.prompt("Your comment");
        if (text.isEmpty()) { Console.error("Comment cannot be empty."); return; }
        ts.addComment(id, user.getUsername(), text);
        Console.success("Comment added!");
        Console.pause();
    }

    private void searchTickets() {
        Console.section("Search My Tickets");
        String kw = Console.prompt("Enter keyword");
        List<Ticket> results = ts.myTickets(user.getUsername());
        String kwl = kw.toLowerCase();
        results.removeIf(t ->
            !t.getTitle().toLowerCase().contains(kwl) &&
            !t.getDescription().toLowerCase().contains(kwl));
        if (results.isEmpty()) Console.info("No matching tickets found.");
        else { printHeader(); results.forEach(t -> System.out.println(t.toSummary())); }
        Console.pause();
    }

    private void changePassword() {
        Console.section("Change Password");
        String old  = Console.prompt("Current password");
        String neu  = Console.prompt("New password");
        String conf = Console.prompt("Confirm new password");
        if (!neu.equals(conf)) { Console.error("Passwords do not match."); return; }
        if (us.changePassword(user.getUsername(), old, neu))
            Console.success("Password changed successfully!");
        else
            Console.error("Incorrect current password.");
        Console.pause();
    }

    private void printHeader() {
        System.out.printf("  %-7s %-30s %-12s %-10s %-10s %s%n",
            "ID", "Title", "Category", "Priority", "Status", "Raised By");
        Console.divider();
    }
}
