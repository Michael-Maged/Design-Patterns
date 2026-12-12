package org.nonprofit.core.security;

/**
 * Who is signed in right now. There is one session for the whole program
 * (one person uses the console or the window at a time), so its state is
 * static, like the Singletons. Any module may ask it about the current user
 * because it lives in {@code core}; for example a protection proxy checks
 * {@code Session.hasRole(Role.ADMIN, Role.FINANCE)} before a sensitive call.
 */
public final class Session {
    private static User current;

    private Session() {
    }

    /**
     * Signs in if the username and password match.
     *
     * @return the signed-in user
     * @throws IllegalArgumentException if they do not match
     */
    public static synchronized User login(UserService users, String username, String password) {
        User user = users.authenticate(username, password);
        if (user == null) {
            throw new IllegalArgumentException("Wrong username or password");
        }
        current = user;
        return user;
    }

    public static synchronized void logout() {
        current = null;
    }

    /** @return the signed-in user, or null if nobody is signed in */
    public static synchronized User currentUser() {
        return current;
    }

    public static synchronized boolean isLoggedIn() {
        return current != null;
    }

    /** True if someone is signed in and their role is one of {@code roles}. */
    public static synchronized boolean hasRole(Role... roles) {
        if (current == null) {
            return false;
        }
        for (Role role : roles) {
            if (current.getRole() == role) {
                return true;
            }
        }
        return false;
    }

    /** @throws IllegalStateException unless the signed-in user has one of {@code roles} */
    public static void require(Role... roles) {
        if (!hasRole(roles)) {
            throw new IllegalStateException("Access denied: this needs one of these roles: "
                    + java.util.Arrays.toString(roles));
        }
    }
}
