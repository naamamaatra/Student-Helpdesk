package helpdesk.ui;

import helpdesk.model.Ticket;
import helpdesk.model.Ticket.*;
import helpdesk.model.User;
import helpdesk.service.TicketService;
import helpdesk.service.UserService;
import helpdesk.util.Console;

import java.util.List;

public class StaffMenu {

    private final User          user;
    private final TicketService ts;
    private final UserService   us;

    public StaffMenu(User user, TicketService ts, UserService us) {
        this.user = user;
        this.ts   = ts;
        this.us   = us;
    }

    public void show() {
        while (true) {
            Console.header("STAFF PORTAL  |  " + user.getFullName());
            int choice = Console.menu(new String[]{
                "View All Open Tickets",
                "View Tickets Assigned to Me",
                "View Ticket Details & Comments",
                "Update Ticket Status",
                "Add Comment / Response",
                "Filter Tickets by Category",
                "Search All Tickets",
                "Change Password",
                "Logout"
            });

            switch (choice) {
                case 1 -> viewOpen();
                case 2 -> viewAssigned();
                case 3 -> viewDetails();
                case 4 -> updateStatus();
                case 5 -> addComment();
                case 6 -> filterByCategory();
                case 7 -> searchAll();
                case 8 -> changePassword();
                case 9 -> { Console.success("Logged out."); return; }
            }
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────────
    private void viewOpen() {
        Console.section("Open Tickets");
        List<Ticket> list = ts.byStatus(Status.OPEN);
        printList(list, "No open tickets — all clear!");
    }

    private void viewAssigned() {
        Console.section("My Assigned Tickets");
        List<Ticket> list = ts.assignedToMe(user.getUsername());
        printList(list, "No tickets assigned to you.");
    }

    private void viewDetails() {
        Console.section("Ticket Details");
        int id = Console.promptInt("Ticket ID");
        Ticket t = ts.getById(id);
        if (t == null) { Console.error("Ticket not found."); Console.pause(); return; }
        System.out.println("\n" + t);
        if (!t.getComments().isEmpty()) {
            Console.section("Comments");
            t.getComments().forEach(System.out::println);
        } else {
            Console.info("No comments yet.");
        }
        Console.pause();
    }

    private void updateStatus() {
        Console.section("Update Ticket Status");
        int id = Console.promptInt("Ticket ID");
        Ticket t = ts.getById(id);
        if (t == null) { Console.error("Ticket not found."); Console.pause(); return; }
        System.out.println("  Current status: " + Console.YELLOW + t.getStatus() + Console.RESET);
        Status newStatus = Console.pickEnum(Status.class, "New Status:");
        ts.updateStatus(id, newStatus);
        Console.success("Status updated to " + newStatus);
        Console.pause();
    }

    private void addComment() {
        Console.section("Add Comment / Response");
        int id = Console.promptInt("Ticket ID");
        if (ts.getById(id) == null) { Console.error("Ticket not found."); Console.pause(); return; }
        String text = Console.prompt("Response / comment");
        if (text.isEmpty()) { Console.error("Comment cannot be empty."); return; }
        ts.addComment(id, user.getUsername(), text);
        Console.success("Response added to ticket #" + id);
        Console.pause();
    }

    private void filterByCategory() {
        Console.section("Filter by Category");
        Category cat = Console.pickEnum(Category.class, "Select Category:");
        List<Ticket> list = ts.byCategory(cat);
        printList(list, "No tickets in category: " + cat);
    }

    private void searchAll() {
        Console.section("Search All Tickets");
        String kw = Console.prompt("Keyword");
        List<Ticket> list = ts.search(kw);
        printList(list, "No tickets match '" + kw + "'");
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

    private void printList(List<Ticket> list, String emptyMsg) {
        if (list.isEmpty()) {
            Console.info(emptyMsg);
        } else {
            System.out.printf("  %-7s %-30s %-12s %-10s %-10s %s%n",
                "ID", "Title", "Category", "Priority", "Status", "Raised By");
            Console.divider();
            list.forEach(t -> System.out.println(t.toSummary()));
        }
        Console.pause();
    }
}
