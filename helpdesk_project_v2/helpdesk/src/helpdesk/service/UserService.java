package helpdesk.service;

import helpdesk.model.User;
import helpdesk.model.User.Role;
import helpdesk.util.DataStore;

import java.util.Collection;

public class UserService {

    private final DataStore store = DataStore.getInstance();

    // ── Authentication ────────────────────────────────────────────────────────
    public User login(String username, String password) {
        User u = store.findUser(username);
        if (u != null && u.getPassword().equals(password)) return u;
        return null;
    }

    // ── Registration (students self-register; staff added by admin) ───────────
    public boolean register(String username, String password,
                            String fullName, String email, Role role) {
        if (store.userExists(username)) return false;
        store.addUser(new User(username, password, fullName, email, role));
        return true;
    }

    // ── Password change ───────────────────────────────────────────────────────
    public boolean changePassword(String username, String oldPwd, String newPwd) {
        User u = store.findUser(username);
        if (u == null || !u.getPassword().equals(oldPwd)) return false;
        u.setPassword(newPwd);
        return true;
    }

    // ── Queries ───────────────────────────────────────────────────────────────
    public Collection<User> allUsers()   { return store.allUsers(); }
    public User findUser(String name)    { return store.findUser(name); }
    public boolean exists(String name)   { return store.userExists(name); }
}
