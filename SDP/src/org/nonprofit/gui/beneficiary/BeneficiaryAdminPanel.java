package org.nonprofit.gui.beneficiary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.nonprofit.beneficiary.command.HistoryEntry;
import org.nonprofit.gui.common.Ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * MVC pattern (view): the Beneficiaries admin tab. The command history log
 * (newest first), Undo / Redo buttons that say what they would do, and a
 * Refresh button. It never calls a service; {@link BeneficiaryAdminTab}
 * (the controller) tells it what to show.
 */
public class BeneficiaryAdminPanel {
    private final Button undo = Ui.button("Undo", "beneficiary-admin-undo");
    private final Button redo = Ui.button("Redo", "beneficiary-admin-redo");
    private final Button refresh = Ui.button("Refresh", "beneficiary-admin-refresh");
    private final TableView<HistoryEntry> log = Ui.table("beneficiary-admin-log", "No beneficiary changes yet");
    private final Label counts = new Label();
    private final Label next = new Label();
    private final Label status = Ui.statusBar("beneficiary-admin-status");
    private final VBox root;

    public BeneficiaryAdminPanel() {
        log.getColumns().add(Ui.column("Time", 150, HistoryEntry::getTimeText));
        log.getColumns().add(Ui.column("User", 100, HistoryEntry::getUsername));
        log.getColumns().add(Ui.column("Action", 70, HistoryEntry::getAction));
        log.getColumns().add(Ui.column("Change", 520, HistoryEntry::getDescription));
        counts.setId("beneficiary-admin-counts");
        counts.getStyleClass().add("muted");
        next.setId("beneficiary-admin-next");
        next.getStyleClass().add("muted");

        Node logSection = Ui.section("Command history (beneficiary changes)",
                Ui.toolbar(undo, redo, Ui.gap(), refresh, Ui.spacer(), counts), log);
        VBox.setVgrow(logSection, Priority.ALWAYS);
        root = new VBox(10, logSection, next, status);
        root.setStyle("-fx-padding: 12 0 0 0;");
    }

    public void onUndo(Runnable action) {
        undo.setOnAction(e -> action.run());
    }

    public void onRedo(Runnable action) {
        redo.setOnAction(e -> action.run());
    }

    public void onRefresh(Runnable action) {
        refresh.setOnAction(e -> action.run());
    }

    /** The newest entry first. */
    public void showLog(List<HistoryEntry> entries, String summary) {
        List<HistoryEntry> newestFirst = new ArrayList<>(entries);
        Collections.reverse(newestFirst);
        log.getItems().setAll(newestFirst);
        counts.setText(summary);
    }

    /** @param undoText what Undo would undo, or null; @param redoText what Redo would redo, or null */
    public void showUndoRedo(String undoText, String redoText) {
        undo.setDisable(undoText == null);
        redo.setDisable(redoText == null);
        next.setText("Undo: " + (undoText == null ? "nothing" : undoText) + "    |    Redo: "
                + (redoText == null ? "nothing" : redoText));
    }

    public void showStatus(String text) {
        status.setText(text);
    }

    public Node getRoot() {
        return root;
    }
}
