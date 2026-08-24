package helpdesk.ui;

import helpdesk.model.Ticket;
import helpdesk.model.Ticket.*;
import helpdesk.model.User;
import helpdesk.model.User.Role;
import helpdesk.service.TicketService;
import helpdesk.service.UserService;
import helpdesk.util.Console;

import java.util.List;
import java.util.Map;

public class AdminMenu {

    private final User          user;
    private final TicketService ts;
    private final UserService   us;

    public AdminMenu(User user, TicketService ts, UserService us) {
        this.user = user;
        this.ts   = ts;
        this.us   = us;
    }

    public void show() {
        while (true) {
            Console.header("ADMIN PORTAL  |  " + user.getFullName());
            int choice = Console.menu(new String[]{
                "Dashboard / Statistics",
                "View All Tickets",
                "View Ticket Details",
                "Assign Ticket to Staff",
                "Update Ticket Status",
                "Update Ticket Priority",
                "Add Comment to Ticket",
                "Filter Tickets by Status",
                "Filter Tickets by Category",
                "Search Tickets",
                "View All Users",
                "Add New Staff Account",
                "Logout"
            });

            switch (choice) {
                case 1  -> dashboard();
                case 2  -> viewAll();
                case 3  -> viewDetails();
                case 4  -> assignTicket();
                case 5  -> updateStatus();
                case 6  -> updatePriority();
                case 7  -> addComment();
                case 8  -> filterByStatus();
                case 9  -> filterByCategory();
                case 10 -> searchTickets();
                case 11 -> listUsers();
                case 12 -> addStaff();
                case 13 -> { Console.success("Admin logged out."); return; }
            }
        }
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────
    private void dashboard() {
        Console.section("Help Desk Dashboard");

        System.out.println(Console.BOLD + "\n  Tickets by Status:" + Console.RESET);
        Map<Status, Long> byStatus = ts.countByStatus();
        byStatus.forEach((s, c) ->
            System.out.printf("    %-15s : %s%n", s, bar(c, 20)));

        System.out.println(Console.BOLD + "\n  Tickets by Priority:" + Console.RESET);
        ts.countByPriority().forEach((p, c) ->
            System.out.printf("    %-10s : %s%n", p, bar(c, 20)));

        System.out.println(Console.BOLD + "\n  Tickets by Category:" + Console.RESET);
        ts.countByCategory().forEach((c, cnt) ->
            System.out.printf("    %-15s : %s%n", c, bar(cnt, 20)));

        long total = ts.allTickets().size();
        System.out.println("\n  " + Console.CYAN + Console.BOLD +
            "Total tickets: " + total + Console.RESET);
        Console.pause();
    }

    private String bar(long count, int scale) {
        long bars = Math.min(count * 2, scale);
        return Console.CYAN + "█".repeat((int) bars) + Console.RESET +
               "  " + count;
    }

    // ── Ticket views ──────────────────────────────────────────────────────────
    private void viewAll() {
        Console.section("All Tickets");
        List<Ticket> list = ts.allTickets();
        if (list.isEmpty()) { Console.info("No tickets in the system."); }
        else {
            printHeader();
            list.forEach(t -> System.out.println(t.toSummary()));
        }
        Console.pause();
    }

    private void viewDetails() {
        Console.section("Ticket Details");
        int id = Console.promptInt("Ticket ID");
        Ticket t = ts.getById(id);
        if (t == null) { Console.error("Ticket not found."); Console.pause(); return; }
        System.out.println("\n" + t);
        if (!t.getComments().isEmpty()) {
            Console.section("Comments (" + t.getComments().size() + ")");
            t.getComments().forEach(System.out::println);
        } else {
            Console.info("No comments.");
        }
        Console.pause();
    }

    // ── Ticket actions ────────────────────────────────────────────────────────
    private void assignTicket() {
        Console.section("Assign Ticket to Staff");
        int id = Console.promptInt("Ticket ID");
        if (ts.getById(id) == null) { Console.error("Ticket not found."); Console.pause(); return; }

        Console.section("Staff Accounts");
        us.allUsers().stream()
            .filter(User::isStaff)
            .forEach(u -> System.out.println("    " + u));

        String staff = Console.prompt("Enter staff username");
        User staffUser = us.findUser(staff);
        if (staffUser == null || !staffUser.isStaff()) {
            Console.error("Staff user not found."); Console.pause(); return;
        }
        ts.assign(id, staff);
        Console.success("Ticket #" + id + " assigned to " + staffUser.getFullName());
        Console.pause();
    }

    private void updateStatus() {
        Console.section("Update Ticket Status");
        int id = Console.promptInt("Ticket ID");
        Ticket t = ts.getById(id);
        if (t == null) { Console.error("Ticket not found."); Console.pause(); return; }
        System.out.println("  Current: " + Console.YELLOW + t.getStatus() + Console.RESET);
        Status s = Console.pickEnum(Status.class, "New Status:");
        ts.updateStatus(id, s);
        Console.success("Status updated to " + s);
        Console.pause();
    }

    private void updatePriority() {
        Console.section("Update Ticket Priority");
        int id = Console.promptInt("Ticket ID");
        Ticket t = ts.getById(id);
        if (t == null) { Console.error("Ticket not found."); Console.pause(); return; }
        System.out.println("  Current: " + Console.YELLOW + t.getPriority() + Console.RESET);
        Priority p = Console.pickEnum(Priority.class, "New Priority:");
        ts.updatePriority(id, p);
        Console.success("Priority updated to " + p);
        Console.pause();
    }

    private void addComment() {
        Console.section("Add Comment");
        int id = Console.promptInt("Ticket ID");
        if (ts.getById(id) == null) { Console.error("Ticket not found."); Console.pause(); return; }
        String text = Console.prompt("Comment text");
        ts.addComment(id, user.getUsername(), text);
        Console.success("Comment added.");
        Console.pause();
    }

    // ── Filters ───────────────────────────────────────────────────────────────
    private void filterByStatus() {
        Status s = Console.pickEnum(Status.class, "Filter by Status:");
        List<Ticket> list = ts.byStatus(s);
        Console.section("Tickets with status: " + s);
        printAndPause(list, "No tickets with status: " + s);
    }

    private void filterByCategory() {
        Category c = Console.pickEnum(Category.class, "Filter by Category:");
        List<Ticket> list = ts.byCategory(c);
        Console.section("Tickets in category: " + c);
        printAndPause(list, "No tickets in category: " + c);
    }

    private void searchTickets() {
        Console.section("Search Tickets");
        String kw = Console.prompt("Keyword");
        List<Ticket> list = ts.search(kw);
        printAndPause(list, "No matches for '" + kw + "'");
    }

    // ── User management ───────────────────────────────────────────────────────
    private void listUsers() {
        Console.section("All Users");
        System.out.printf("  %-15s %-20s %-25s %-8s%n",
            "Username", "Full Name", "Email", "Role");
        Console.divider();
        us.allUsers().forEach(u -> System.out.println("  " + u));
        Console.pause();
    }

    private void addStaff() {
        Console.section("Add Staff Account");
        String username = Console.prompt("Username");
        if (us.exists(username)) { Console.error("Username already taken."); Console.pause(); return; }
        String password  = Console.prompt("Password");
        String fullName  = Console.prompt("Full name");
        String email     = Console.prompt("Email");
        us.register(username, password, fullName, email, Role.STAFF);
        Console.success("Staff account '" + username + "' created.");
        Console.pause();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private void printHeader() {
        System.out.printf("  %-7s %-30s %-12s %-10s %-10s %s%n",
            "ID", "Title", "Category", "Priority", "Status", "Raised By");
        Console.divider();
    }

    private void printAndPause(List<Ticket> list, String emptyMsg) {
        if (list.isEmpty()) Console.info(emptyMsg);
        else { printHeader(); list.forEach(t -> System.out.println(t.toSummary())); }
        Console.pause();
    }
}
