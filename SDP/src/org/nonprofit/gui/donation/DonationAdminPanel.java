package org.nonprofit.gui.donation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.nonprofit.donation.proxy.AuditEntry;
import org.nonprofit.gui.common.Ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * MVC pattern (view): the Donations admin tab. A read-only table of the
 * donation proxy's audit log with a "Show denied only" filter and a Refresh
 * button. It never calls a service; {@link DonationAdminTab} (the controller)
 * tells it what to show.
 */
public class DonationAdminPanel {
    private final CheckBox deniedOnly = new CheckBox("Show denied only");
    private final Button refresh = Ui.button("Refresh", "donation-admin-refresh");
    private final TableView<AuditEntry> log = Ui.table("donation-admin-log", "No donation calls yet");
    private final Label counts = new Label();
    private final Label status = Ui.statusBar("donation-admin-status");
    private final VBox root;

    public DonationAdminPanel() {
        deniedOnly.setId("donation-admin-denied-only");
        log.getColumns().add(Ui.column("Time", 150, AuditEntry::getTimeText));
        log.getColumns().add(Ui.column("User", 110, AuditEntry::getUsername));
        log.getColumns().add(Ui.column("Role", 90, AuditEntry::getRoleText));
        log.getColumns().add(Ui.column("Operation", 260, AuditEntry::getOperation));
        log.getColumns().add(Ui.column("Result", 80, AuditEntry::getResult));
        counts.setId("donation-admin-counts");
        counts.getStyleClass().add("muted");

        Node logSection = Ui.section("Audit log (donation proxy)",
                Ui.toolbar(refresh, Ui.gap(), deniedOnly, Ui.spacer(), counts), log);
        VBox.setVgrow(logSection, Priority.ALWAYS);
        root = new VBox(10, logSection, status);
        root.setStyle("-fx-padding: 12 0 0 0;");
    }

    public void onRefresh(Runnable action) {
        refresh.setOnAction(e -> action.run());
    }

    public void onDeniedOnly(Runnable action) {
        deniedOnly.setOnAction(e -> action.run());
    }

    public boolean isDeniedOnly() {
        return deniedOnly.isSelected();
    }

    /** The newest call first. */
    public void showLog(List<AuditEntry> entries, String summary) {
        List<AuditEntry> newestFirst = new ArrayList<>(entries);
        Collections.reverse(newestFirst);
        log.getItems().setAll(newestFirst);
        counts.setText(summary);
    }

    public void showStatus(String text) {
        status.setText(text);
    }

    public Node getRoot() {
        return root;
    }
}
