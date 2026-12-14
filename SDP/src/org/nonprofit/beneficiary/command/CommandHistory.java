package org.nonprofit.beneficiary.command;

import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.nonprofit.core.security.Session;
import org.nonprofit.core.security.User;

/**
 * COMMAND pattern (Invoker): runs {@link BeneficiaryCommand}s and keeps
 * them on two stacks, so the last change can be undone and an undone change
 * redone. It never needs to know what a command does: it only calls
 * {@code execute()}, {@code undo()} and {@code describe()}.
 *
 * <ul>
 *   <li>{@link #run} executes a command and pushes it on the undo stack.
 *       A new command empties the redo stack (the undone changes are no longer
 *       "next").</li>
 *   <li>{@link #undo} pops the undo stack, undoes the command and pushes it on
 *       the redo stack; {@link #redo} does the opposite.</li>
 * </ul>
 *
 * Every run, undo and redo is also written to a log with the signed-in user
 * ({@link #history()}), so the admin can see who did what. One history is
 * shared by the console screen, the GUI screen and the Beneficiaries admin
 * tab (DataStore creates it).
 */
public class CommandHistory {
    private final Deque<BeneficiaryCommand> undoStack = new ArrayDeque<>();
    private final Deque<BeneficiaryCommand> redoStack = new ArrayDeque<>();
    private final List<HistoryEntry> log = new ArrayList<>();

    /**
     * Executes the command and remembers it. A command that fails (a broken
     * rule) changes nothing and is not remembered.
     *
     * @return the same command, so the caller can read what it made
     *         (e.g. {@link DistributeCommand#getDistributions()})
     */
    public <T extends BeneficiaryCommand> T run(T command) {
        if (command == null) {
            throw new IllegalArgumentException("Command is required");
        }
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        record(HistoryEntry.Action.DONE, command);
        return command;
    }

    /**
     * Undoes the most recent change.
     *
     * @return the command that was undone
     * @throws IllegalStateException if there is nothing to undo
     */
    public BeneficiaryCommand undo() {
        if (undoStack.isEmpty()) {
            throw new IllegalStateException("Nothing to undo");
        }
        BeneficiaryCommand command = undoStack.peek();
        command.undo(); // if this throws, the command stays where it was
        undoStack.pop();
        redoStack.push(command);
        record(HistoryEntry.Action.UNDONE, command);
        return command;
    }

    /**
     * Does the most recently undone change again.
     *
     * @return the command that was redone
     * @throws IllegalStateException if there is nothing to redo
     */
    public BeneficiaryCommand redo() {
        if (redoStack.isEmpty()) {
            throw new IllegalStateException("Nothing to redo");
        }
        BeneficiaryCommand command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);
        record(HistoryEntry.Action.REDONE, command);
        return command;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /** @return what Undo would undo, or null if nothing */
    public String nextUndo() {
        return undoStack.isEmpty() ? null : undoStack.peek().describe();
    }

    /** @return what Redo would redo, or null if nothing */
    public String nextRedo() {
        return redoStack.isEmpty() ? null : redoStack.peek().describe();
    }

    /** Every run, undo and redo, oldest first. */
    public List<HistoryEntry> history() {
        return new ArrayList<>(log);
    }

    private void record(HistoryEntry.Action action, BeneficiaryCommand command) {
        User user = Session.currentUser();
        String username = user == null ? HistoryEntry.NOBODY : user.getUsername();
        log.add(new HistoryEntry(LocalDateTime.now(), username, action, command.describe()));
    }
}
