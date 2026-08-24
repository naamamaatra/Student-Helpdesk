package helpdesk.service;

import helpdesk.model.Comment;
import helpdesk.model.Ticket;
import helpdesk.model.Ticket.*;
import helpdesk.util.DataStore;

import java.util.*;
import java.util.stream.Collectors;

public class TicketService {

    private final DataStore store = DataStore.getInstance();

    // ── Create ────────────────────────────────────────────────────────────────
    public Ticket raise(String title, String description,
                        String raisedBy, Priority priority, Category category) {
        Ticket t = new Ticket(title, description, raisedBy, priority, category);
        store.addTicket(t);
        return t;
    }

    // ── Read ──────────────────────────────────────────────────────────────────
    public Ticket getById(int id) { return store.findTicket(id); }

    public List<Ticket> allTickets() {
        return new ArrayList<>(store.allTickets());
    }

    public List<Ticket> myTickets(String username) {
        return store.ticketsByUser(username);
    }

    public List<Ticket> assignedToMe(String staff) {
        return store.ticketsAssignedTo(staff);
    }

    public List<Ticket> byStatus(Status s) {
        return store.ticketsByStatus(s);
    }

    public List<Ticket> byCategory(Category c) {
        return store.ticketsByCategory(c);
    }

    public List<Ticket> search(String keyword) {
        String kw = keyword.toLowerCase();
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : store.allTickets()) {
            if (t.getTitle().toLowerCase().contains(kw)
                || t.getDescription().toLowerCase().contains(kw))
                out.add(t);
        }
        return out;
    }

    // ── Update ────────────────────────────────────────────────────────────────
    public boolean updateStatus(int id, Status newStatus) {
        Ticket t = store.findTicket(id);
        if (t == null) return false;
        t.setStatus(newStatus);
        return true;
    }

    public boolean assign(int id, String staffUsername) {
        Ticket t = store.findTicket(id);
        if (t == null) return false;
        t.setAssignedTo(staffUsername);
        if (t.getStatus() == Status.OPEN)
            t.setStatus(Status.IN_PROGRESS);
        return true;
    }

    public boolean updatePriority(int id, Priority p) {
        Ticket t = store.findTicket(id);
        if (t == null) return false;
        t.setPriority(p);
        return true;
    }

    // ── Comments ──────────────────────────────────────────────────────────────
    public boolean addComment(int ticketId, String author, String text) {
        Ticket t = store.findTicket(ticketId);
        if (t == null) return false;
        t.addComment(new Comment(author, text));
        return true;
    }

    // ── Stats ─────────────────────────────────────────────────────────────────
    public Map<Status, Long> countByStatus() {
        Map<Status, Long> map = new LinkedHashMap<>();
        for (Status s : Status.values()) map.put(s, 0L);
        for (Ticket t : store.allTickets())
            map.merge(t.getStatus(), 1L, Long::sum);
        return map;
    }

    public Map<Category, Long> countByCategory() {
        Map<Category, Long> map = new LinkedHashMap<>();
        for (Category c : Category.values()) map.put(c, 0L);
        for (Ticket t : store.allTickets())
            map.merge(t.getCategory(), 1L, Long::sum);
        return map;
    }

    public Map<Priority, Long> countByPriority() {
        Map<Priority, Long> map = new LinkedHashMap<>();
        for (Priority p : Priority.values()) map.put(p, 0L);
        for (Ticket t : store.allTickets())
            map.merge(t.getPriority(), 1L, Long::sum);
        return map;
    }
}
