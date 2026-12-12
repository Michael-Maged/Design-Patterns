package org.nonprofit.core.security;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Create, read, update and delete the system's users, and check a login.
 * Used by the admin pages (Users tab / console admin menu) and by
 * {@link Session#login}.
 *
 * Rules: usernames are unique and not case-sensitive, passwords have at least
 * 6 characters, and the system always keeps at least one {@link Role#ADMIN}
 * (the last admin can be neither deleted nor demoted), so nobody can lock the
 * admin pages for good.
 */
public class UserService {
    private static final int MIN_PASSWORD = 6;

    private final Map<String, User> users = new LinkedHashMap<>();

    public synchronized User addUser(String username, String fullName, String password, Role role) {
        String key = key(username);
        if (users.containsKey(key)) {
            throw new IllegalArgumentException("Username " + username.trim() + " is already taken");
        }
        User user = new User(username.trim(), requireName(fullName), requirePassword(password), requireRole(role));
        users.put(key, user);
        return user;
    }

    /** @return the user, or null if there is none with that username */
    public synchronized User findUser(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        return users.get(key(username));
    }

    public synchronized List<User> listUsers() {
        return new ArrayList<>(users.values());
    }

    public synchronized User updateUser(String username, String fullName, Role role) {
        User user = require(username);
        requireRole(role);
        if (user.isAdmin() && role != Role.ADMIN && adminCount() == 1) {
            throw new IllegalStateException(user.getUsername() + " is the last admin and must stay an admin");
        }
        user.setFullName(requireName(fullName));
        user.setRole(role);
        return user;
    }

    public synchronized void resetPassword(String username, String newPassword) {
        require(username).setPassword(requirePassword(newPassword));
    }

    /** The signed-in user cannot delete themselves, and the last admin cannot be deleted. */
    public synchronized void removeUser(String username) {
        User user = require(username);
        User current = Session.currentUser();
        if (current != null && current.getUsername().equalsIgnoreCase(user.getUsername())) {
            throw new IllegalStateException("You cannot delete the account you are signed in with");
        }
        if (user.isAdmin() && adminCount() == 1) {
            throw new IllegalStateException(user.getUsername() + " is the last admin and cannot be deleted");
        }
        users.remove(key(username));
    }

    /** @return the user if the username and password match, otherwise null (the caller does not learn which was wrong) */
    public synchronized User authenticate(String username, String password) {
        User user = findUser(username);
        return user != null && user.checkPassword(password) ? user : null;
    }

    private int adminCount() {
        int count = 0;
        for (User user : users.values()) {
            if (user.isAdmin()) {
                count++;
            }
        }
        return count;
    }

    private User require(String username) {
        User user = findUser(username);
        if (user == null) {
            throw new IllegalArgumentException("No user " + username);
        }
        return user;
    }

    private static String key(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        String trimmed = username.trim();
        if (trimmed.contains(" ")) {
            throw new IllegalArgumentException("Username cannot contain spaces");
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    private static String requireName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
        return fullName.trim();
    }

    private static String requirePassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD) {
            throw new IllegalArgumentException("Password must have at least " + MIN_PASSWORD + " characters");
        }
        return password;
    }

    private static Role requireRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
        return role;
    }
}
