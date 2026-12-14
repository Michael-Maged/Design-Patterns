package org.nonprofit.beneficiary.command;

/**
 * COMMAND pattern (Command): one change to beneficiary data, packed as an
 * object that knows how to do itself and how to undo itself.
 *
 * The screens build a command and hand it to the {@link CommandHistory}
 * (the Invoker), which runs it and keeps it so it can be undone and redone
 * later. The work itself is done by the
 * {@link org.nonprofit.beneficiary.model.BeneficiaryService} (the Receiver).
 */
public interface BeneficiaryCommand {

    /**
     * Does the change. Called once by {@link CommandHistory#run} and again by
     * {@link CommandHistory#redo} after an undo; a redo puts back the very
     * same records (same ids), it does not make new ones.
     *
     * @throws IllegalArgumentException or IllegalStateException if a rule is
     *         broken; nothing has changed then
     */
    void execute();

    /** Puts everything back exactly as it was before {@link #execute()}. */
    void undo();

    /** One line for the history, e.g. "Distribute 6 x food parcel (Winter Food Program): ...". */
    String describe();
}
