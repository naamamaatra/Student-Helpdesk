package helpdesk.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Ticket {

    public enum Status   { OPEN, IN_PROGRESS, RESOLVED, CLOSED }
    public enum Priority { LOW, MEDIUM, HIGH, URGENT }
    public enum Category { IT_SUPPORT, LIBRARY, HOSTEL, ACADEMICS, CANTEEN, TRANSPORT, OTHER }

    private static int counter = 1;

    private final int    ticketId;
    private final String title;
    private final String description;
    private final String raisedBy;
    private String       assignedTo;
    private Status       status;
    private Priority     priority;
    private Category     category;
    private final LocalDateTime createdAt;
    private LocalDateTime       updatedAt;
    private final List<Comment> comments = new ArrayList<>();

    public Ticket(String title, String description, String raisedBy,
                  Priority priority, Category category) {
        this.ticketId    = counter++;
        this.title       = title;
        this.description = description;
        this.raisedBy    = raisedBy;
        this.priority    = priority;
        this.category    = category;
        this.status      = Status.OPEN;
        this.createdAt   = LocalDateTime.now();
        this.updatedAt   = LocalDateTime.now();
    }

    public int       getTicketId()    { return ticketId; }
    public String    getTitle()       { return title; }
    public String    getDescription() { return description; }
    public String    getRaisedBy()    { return raisedBy; }
    public String    getAssignedTo()  { return assignedTo; }
    public Status    getStatus()      { return status; }
    public Priority  getPriority()    { return priority; }
    public Category  getCategory()    { return category; }
    public LocalDateTime getCreatedAt()  { return createdAt; }
    public LocalDateTime getUpdatedAt()  { return updatedAt; }
    public List<Comment> getComments()   { return comments; }

    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; touch(); }
    public void setStatus(Status status)         { this.status = status;          touch(); }
    public void setPriority(Priority priority)   { this.priority = priority;      touch(); }
    public void addComment(Comment c)            { comments.add(c);               touch(); }

    private void touch() { this.updatedAt = LocalDateTime.now(); }

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    @Override
    public String toString() {
        String border = "+------------------------------------------------------------+";
        return String.format(
            "%s%n" +
            "| Ticket #%-4d                                               |%n" +
            "| Title    : %-48s |%n" +
            "| Category : %-15s  Priority : %-10s            |%n" +
            "| Status   : %-15s  Assigned : %-20s |%n" +
            "| Raised by: %-20s                              |%n" +
            "| Created  : %-20s  Updated  : %-17s |%n" +
            "| Desc     : %-48s |%n" +
            "%s",
            border,
            ticketId,
            title.length() > 48 ? title.substring(0, 45) + "..." : title,
            category, priority,
            status, (assignedTo != null ? assignedTo : "Unassigned"),
            raisedBy,
            createdAt.format(FMT), updatedAt.format(FMT),
            description.length() > 48 ? description.substring(0, 45) + "..." : description,
            border
        );
    }

    public String toSummary() {
        return String.format("  [#%-4d] %-30s %-12s %-10s %-11s by: %s",
            ticketId, title, category, priority, status, raisedBy);
    }
}
