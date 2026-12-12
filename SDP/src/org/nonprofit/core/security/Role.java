package org.nonprofit.core.security;

import java.util.Locale;

/**
 * What a signed-in user is allowed to do. Only {@link #ADMIN} opens the
 * admin pages; modules can check other roles too (for example the donation
 * proxy lets {@link #FINANCE} print tax statements).
 */
public enum Role {
    ADMIN,
    FINANCE,
    STAFF,
    VOLUNTEER;

    /** "admin", " Finance " ... → the role; anything else is refused. */
    public static Role fromString(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown role: " + text.trim()
                    + " (use admin, finance, staff or volunteer)");
        }
    }
}
