package helpdesk.util;

import helpdesk.model.Ticket;
import helpdesk.model.User;
import helpdesk.model.User.Role;
import helpdesk.model.Ticket.Priority;
import helpdesk.model.Ticket.Category;

import java.util.*;

/**
 * Central in-memory store backed entirely by Java Collections.
 *
 * Users   → HashMap<String, User>      (key = username)
 * Tickets → HashMap<Integer, Ticket>   (key = ticketId)
 *
 * No database or file I/O is required.
 */
public class DataStore {

    // ── Singleton ─────────────────────────────────────────────────────────────
    private static DataStore instance;
    private DataStore() { seed(); }
    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    // ── Storage ───────────────────────────────────────────────────────────────
    private final Map<String, User>    users   = new LinkedHashMap<>();
    private final Map<Integer, Ticket> tickets = new LinkedHashMap<>();

    // ── User ops ──────────────────────────────────────────────────────────────
    public void    addUser(User u)         { users.put(u.getUsername(), u); }
    public User    findUser(String name)   { return users.get(name); }
    public boolean userExists(String name) { return users.containsKey(name); }
    public Collection<User> allUsers()     { return users.values(); }

    // ── Ticket ops ────────────────────────────────────────────────────────────
    public void    addTicket(Ticket t)   { tickets.put(t.getTicketId(), t); }
    public Ticket  findTicket(int id)    { return tickets.get(id); }
    public Collection<Ticket> allTickets() { return tickets.values(); }

    public List<Ticket> ticketsByUser(String username) {
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : tickets.values())
            if (t.getRaisedBy().equals(username)) out.add(t);
        return out;
    }

    public List<Ticket> ticketsByStatus(Ticket.Status s) {
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : tickets.values())
            if (t.getStatus() == s) out.add(t);
        return out;
    }

    public List<Ticket> ticketsByCategory(Category c) {
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : tickets.values())
            if (t.getCategory() == c) out.add(t);
        return out;
    }

    public List<Ticket> ticketsAssignedTo(String staff) {
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : tickets.values())
            if (staff.equals(t.getAssignedTo())) out.add(t);
        return out;
    }

    // ── Seed data (demo accounts + sample tickets) ────────────────────────────
    private void seed() {
        // Accounts
        addUser(new User("admin",    "admin123",   "Admin User",       "admin@campus.edu",    Role.ADMIN));
        addUser(new User("staff1",   "staff123",   "Rajesh Kumar",     "rajesh@campus.edu",   Role.STAFF));
        addUser(new User("staff2",   "staff123",   "Priya Sharma",     "priya@campus.edu",    Role.STAFF));
        addUser(new User("student1", "pass123",    "Arjun Nair",       "arjun@campus.edu",    Role.STUDENT));
        addUser(new User("student2", "pass123",    "Meera Patel",      "meera@campus.edu",    Role.STUDENT));
        addUser(new User("student3", "pass123",    "Vikram Singh",     "vikram@campus.edu",   Role.STUDENT));

        // Sample tickets
        Ticket t1 = new Ticket("Wi-Fi not working in Block A",
                "No internet in Room 204, Block A, since yesterday morning.",
                "student1", Priority.HIGH, Category.IT_SUPPORT);
        t1.setAssignedTo("staff1");
        t1.setStatus(Ticket.Status.IN_PROGRESS);
        addTicket(t1);

        Ticket t2 = new Ticket("Library book not returned by peer",
                "Book ID LIB-3421 was due last week but not returned.",
                "student2", Priority.MEDIUM, Category.LIBRARY);
        addTicket(t2);

        Ticket t3 = new Ticket("Hostel room fan not working",
                "Ceiling fan in Room 112, Hostel B is faulty.",
                "student3", Priority.HIGH, Category.HOSTEL);
        t3.setAssignedTo("staff2");
        addTicket(t3);

        Ticket t4 = new Ticket("Wrong marks uploaded for Maths exam",
                "Obtained 87 but portal shows 67. Please verify.",
                "student1", Priority.URGENT, Category.ACADEMICS);
        addTicket(t4);

        Ticket t5 = new Ticket("Canteen food quality complaint",
                "Stale food served on 12-Jun. Need action.",
                "student2", Priority.MEDIUM, Category.CANTEEN);
        t5.setStatus(Ticket.Status.RESOLVED);
        addTicket(t5);
    }
}
