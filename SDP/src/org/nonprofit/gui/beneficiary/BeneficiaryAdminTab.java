package org.nonprofit.gui.beneficiary;

import java.util.List;
import java.util.function.Supplier;

import org.nonprofit.beneficiary.command.BeneficiaryCommand;
import org.nonprofit.beneficiary.command.CommandHistory;
import org.nonprofit.beneficiary.command.HistoryEntry;
import org.nonprofit.gui.admin.AdminTab;
import org.nonprofit.gui.common.Dialogs;

import javafx.scene.Node;

/**
 * MVC pattern (controller) for the Beneficiaries admin tab.
 *
 * COMMAND pattern in the GUI: shows the log of the beneficiary
 * {@link CommandHistory} (every change, undo and redo, who did it and when,
 * newest first) with Undo and Redo buttons. The buttons call the same
 * Invoker as the Beneficiaries screens, so an admin can take back a wrong
 * distribution made by any user.
 *
 * It reads the log through the facade ({@code facade::beneficiaryHistoryLog},
 * admin only) and undoes through {@code facade.beneficiaryHistory()}.
 */
public class BeneficiaryAdminTab implements AdminTab {
    private final CommandHistory history;
    private final Supplier<List<HistoryEntry>> log;
    private final Dialogs dialogs;
    private final BeneficiaryAdminPanel panel = new BeneficiaryAdminPanel();

    /**
     * @param history the Invoker the Undo and Redo buttons call
     * @param log     every run, undo and redo, oldest first
     */
    public BeneficiaryAdminTab(CommandHistory history, Supplier<List<HistoryEntry>> log, Dialogs dialogs) {
        this.history = history;
        this.log = log;
        this.dialogs = dialogs;
        panel.onUndo(() -> act(true));
        panel.onRedo(() -> act(false));
        panel.onRefresh(this::refresh);
    }

    @Override
    public String title() {
        return "Beneficiaries";
    }

    @Override
    public Node content() {
        return panel.getRoot();
    }

    @Override
    public void refresh() {
        try {
            List<HistoryEntry> entries = log.get();
            panel.showLog(entries, entries.size() + " entr" + (entries.size() == 1 ? "y" : "ies"));
            panel.showUndoRedo(history.nextUndo(), history.nextRedo());
        } catch (IllegalArgumentException | IllegalStateException e) {
            dialogs.error(e.getMessage());
        }
    }

    private void act(boolean undo) {
        try {
            BeneficiaryCommand command = undo ? history.undo() : history.redo();
            panel.showStatus((undo ? "Undone: " : "Redone: ") + command.describe());
        } catch (IllegalArgumentException | IllegalStateException e) {
            dialogs.error(e.getMessage());
        }
        refresh();
    }
}
