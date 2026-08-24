package helpdesk.ui;

import helpdesk.model.User;
import helpdesk.model.User.Role;
import helpdesk.service.UserService;
import helpdesk.util.Console;

public class LoginScreen {

    private final UserService us;

    public LoginScreen(UserService us) { this.us = us; }

    /** Returns the authenticated User, or null if user chooses to exit. */
    public User run() {
        while (true) {
            Console.header("Welcome  —  Campus Help Desk");
            int choice = Console.menu(new String[]{
                "Login",
                "Register as Student",
                "Exit"
            });

            switch (choice) {
                case 1 -> {
                    User u = login();
                    if (u != null) return u;
                }
                case 2 -> registerStudent();
                case 3 -> { return null; }
            }
        }
    }

    private User login() {
        Console.section("Login");
        String username = Console.prompt("Username");
        String password = Console.prompt("Password");
        User u = us.login(username, password);
        if (u == null) {
            Console.error("Invalid credentials. Please try again.");
            Console.pause();
            return null;
        }
        Console.success("Welcome back, " + u.getFullName() + "!  [" + u.getRole() + "]");
        return u;
    }

    private void registerStudent() {
        Console.section("Student Registration");
        String username = Console.prompt("Choose a username");
        if (us.exists(username)) {
            Console.error("Username already taken. Choose another.");
            Console.pause();
            return;
        }
        String password  = Console.prompt("Password");
        String confirm   = Console.prompt("Confirm password");
        if (!password.equals(confirm)) {
            Console.error("Passwords do not match.");
            Console.pause();
            return;
        }
        String fullName = Console.prompt("Full name");
        String email    = Console.prompt("Campus email");
        us.register(username, password, fullName, email, Role.STUDENT);
        Console.success("Account created! You can now log in as: " + username);
        Console.pause();
    }
}
