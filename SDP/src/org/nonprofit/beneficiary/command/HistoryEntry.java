package org.nonprofit.beneficiary.command;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * COMMAND pattern (helper): one line of the {@link CommandHistory} log.
 * Who did, undid or redid which command, and when. Immutable.
 */
public final class HistoryEntry {
    /** Shown as the user when nobody is signed in (the stand-alone demo). */
    public static final String NOBODY = "(nobody)";

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** What happened to the command. */
    public enum Action {
        DONE("Done"),
        UNDONE("Undone"),
        REDONE("Redone");

        private final String label;

        Action(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final LocalDateTime time;
    private final String username;
    private final Action action;
    private final String description;

    public HistoryEntry(LocalDateTime time, String username, Action action, String description) {
        this.time = time;
        this.username = username;
        this.action = action;
        this.description = description;
    }

    public LocalDateTime getTime() { return time; }
    public String getUsername() { return username; }
    public Action getAction() { return action; }
    /** The command's {@link BeneficiaryCommand#describe()} text at the time. */
    public String getDescription() { return description; }

    public String getTimeText() {
        return TIME.format(time);
    }

    /** Without the time, e.g. "staff      Undone  Distribute 6 x food parcel (...)". */
    public String describe() {
        return String.format("%-10s %-7s %s", username, action, description);
    }

    /** With the time first. */
    @Override
    public String toString() {
        return getTimeText() + "  " + describe();
    }
}
