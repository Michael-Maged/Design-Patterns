package org.nonprofit.gui.admin;

import java.util.List;

import org.nonprofit.core.security.User;
import org.nonprofit.gui.common.Ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * MVC pattern (view): the Users tab's table and buttons. It never calls a
 * service; {@link UsersTab} (the controller) tells it what to show.
 */
public class UsersPanel {
    private final TableView<User> table = Ui.table("users-table", "No users");
    private final Button add = Ui.button("Add user...", "user-add");
    private final Button edit = Ui.button("Edit...", "user-edit");
    private final Button reset = Ui.button("Reset password...", "user-reset");
    private final Button delete = Ui.button("Delete", "user-delete");
    private final Label status = Ui.statusBar("users-status");
    private final VBox root;

    public UsersPanel() {
        table.getColumns().add(Ui.column("Username", 140, User::getUsername));
        table.getColumns().add(Ui.column("Full name", 220, User::getFullName));
        table.getColumns().add(Ui.column("Role", 120, User::getRole));
        Node section = Ui.section("User accounts", Ui.toolbar(add, edit, reset, Ui.gap(), delete), table);
        VBox.setVgrow(section, Priority.ALWAYS);
        root = new VBox(10, section, status);
        root.setStyle("-fx-padding: 12 0 0 0;");
    }

    public void onAdd(Runnable action) { add.setOnAction(e -> action.run()); }
    public void onEdit(Runnable action) { edit.setOnAction(e -> action.run()); }
    public void onReset(Runnable action) { reset.setOnAction(e -> action.run()); }
    public void onDelete(Runnable action) { delete.setOnAction(e -> action.run()); }

    public void showUsers(List<User> users) {
        Ui.show(table, users, User::getUsername);
    }

    /** @return the selected user, or null */
    public User selected() {
        return table.getSelectionModel().getSelectedItem();
    }

    public void showStatus(String text) {
        status.setText(text);
    }

    public Node getRoot() {
        return root;
    }
}
