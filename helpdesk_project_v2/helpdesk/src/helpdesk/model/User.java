package helpdesk.model;

public class User {

    public enum Role { STUDENT, STAFF, ADMIN }

    private final String username;
    private       String password;
    private final String fullName;
    private final String email;
    private final Role   role;

    public User(String username, String password,
                String fullName, String email, Role role) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email    = email;
        this.role     = role;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getEmail()    { return email; }
    public Role   getRole()     { return role; }

    public void setPassword(String p) { this.password = p; }

    public boolean isAdmin()   { return role == Role.ADMIN;   }
    public boolean isStaff()   { return role == Role.STAFF;   }
    public boolean isStudent() { return role == Role.STUDENT; }

    @Override
    public String toString() {
        return String.format("%-15s %-20s %-25s %-8s",
                username, fullName, email, role);
    }
}
