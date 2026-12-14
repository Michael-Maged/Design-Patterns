package org.nonprofit.donation.proxy;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.nonprofit.core.security.Role;

/**
 * PROXY pattern (helper): one line of the {@link DonationServiceProxy}'s audit
 * log. Who called which operation (with its key argument, e.g. the donor id),
 * when, and whether the proxy let it through. Immutable.
 */
public final class AuditEntry {
    /** Shown as the user when nobody is signed in. */
    public static final String NOBODY = "(nobody)";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime time;
    private final String username;
    private final Role role;
    private final String operation;
    private final boolean allowed;

    /**
     * @param role      null when nobody is signed in
     * @param operation e.g. "removeDonor(DNR-4)"
     */
    public AuditEntry(LocalDateTime time, String username, Role role, String operation, boolean allowed) {
        this.time = time;
        this.username = username;
        this.role = role;
        this.operation = operation;
        this.allowed = allowed;
    }

    public LocalDateTime getTime() { return time; }
    public String getUsername() { return username; }
    /** @return the role, or null when nobody was signed in */
    public Role getRole() { return role; }
    public String getOperation() { return operation; }
    public boolean isAllowed() { return allowed; }

    /** "ALLOWED" or "DENIED". */
    public String getResult() {
        return allowed ? "ALLOWED" : "DENIED";
    }

    /** The role as text, "-" when nobody was signed in. */
    public String getRoleText() {
        return role == null ? "-" : role.name();
    }

    public String getTimeText() {
        return TIME.format(time);
    }

    /** Without the time, e.g. "volunteer (VOLUNTEER)  removeDonor(DNR-4)  -> DENIED". */
    public String describe() {
        return String.format("%-10s %-11s %-32s -> %s", username, "(" + getRoleText() + ")", operation, getResult());
    }

    /** With the time first. */
    @Override
    public String toString() {
        return getTimeText() + "  " + describe();
    }
}
