package helpdesk.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Comment {

    private static int counter = 1;

    private final int           commentId;
    private final String        author;
    private final String        text;
    private final LocalDateTime postedAt;

    public Comment(String author, String text) {
        this.commentId = counter++;
        this.author    = author;
        this.text      = text;
        this.postedAt  = LocalDateTime.now();
    }

    public int    getCommentId() { return commentId; }
    public String getAuthor()    { return author; }
    public String getText()      { return text; }
    public LocalDateTime getPostedAt() { return postedAt; }

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    @Override
    public String toString() {
        return String.format("  💬 [%s] %s : %s",
                postedAt.format(FMT), author, text);
    }
}
