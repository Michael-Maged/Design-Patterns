package org.nonprofit.gui.admin;

import java.util.Arrays;

import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.core.security.Role;
import org.nonprofit.core.security.User;
import org.nonprofit.gui.common.Dialogs;
import org.nonprofit.gui.common.Form;

import javafx.scene.Node;

/**
 * MVC pattern (controller) for the Users admin tab: create, read, update and
 * delete the accounts that can sign in. It reaches them through
 * {@link NonProfitFacade#users()}, which refuses anyone who is not an admin.
 * A broken rule (taken username, short password, deleting the last admin or
 * yourself) is shown as an error dialog.
 */
public class UsersTab implements AdminTab {
    private final NonProfitFacade facade;
    private final Dialogs dialogs;
    private final UsersPanel panel = new UsersPanel();

    public UsersTab(NonProfitFacade facade, Dialogs dialogs) {
        this.facade = facade;
        this.dialogs = dialogs;
        panel.onAdd(() -> run(this::add));
        panel.onEdit(() -> run(this::edit));
        panel.onReset(() -> run(this::resetPassword));
        panel.onDelete(() -> run(this::delete));
    }

    @Override
    public String title() {
        return "Users";
    }

    @Override
    public Node content() {
        return panel.getRoot();
    }

    @Override
    public void refresh() {
        panel.showUsers(facade.users().listUsers());
    }

    private void add() {
        Form form = new Form("Add user")
                .text("username", "Username", "", "no spaces")
                .text("name", "Full name", "")
                .password("password", "Password")
                .choice("role", "Role", Arrays.asList(Role.values()), Role.STAFF);
        dialogs.form(form).ifPresent(v -> {
            User user = facade.users().addUser(v.text("username"), v.text("name"), v.text("password"),
                    v.choice("role", Role.class));
            panel.showStatus("Added " + user);
        });
    }

    private void edit() {
        User user = requireSelected();
        if (user == null) {
            return;
        }
        Form form = new Form("Edit " + user.getUsername())
                .text("name", "Full name", user.getFullName())
                .choice("role", "Role", Arrays.asList(Role.values()), user.getRole());
        dialogs.form(form).ifPresent(v -> {
            facade.users().updateUser(user.getUsername(), v.text("name"), v.choice("role", Role.class));
            panel.showStatus("Updated " + user);
        });
    }

    private void resetPassword() {
        User user = requireSelected();
        if (user == null) {
            return;
        }
        Form form = new Form("New password for " + user.getUsername()).password("password", "New password");
        dialogs.form(form).ifPresent(v -> {
            facade.users().resetPassword(user.getUsername(), v.text("password"));
            panel.showStatus("Password changed for " + user.getUsername());
        });
    }

    private void delete() {
        User user = requireSelected();
        if (user != null && dialogs.confirm("Delete the account " + user.getUsername() + "?")) {
            facade.users().removeUser(user.getUsername());
            panel.showStatus("Deleted " + user.getUsername());
        }
    }

    private User requireSelected() {
        User user = panel.selected();
        if (user == null) {
            dialogs.info("Select a user in the table first.");
        }
        return user;
    }

    /** Runs a button's action, shows a broken rule as an error, then reloads the table. */
    private void run(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            dialogs.error(e.getMessage());
        }
        refresh();
    }
}
