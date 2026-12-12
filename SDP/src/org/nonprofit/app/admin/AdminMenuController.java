package org.nonprofit.app.admin;

import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.core.security.Role;
import org.nonprofit.core.security.User;
import org.nonprofit.core.security.UserService;

/**
 * MVC pattern (controller): the console admin pages. Only an
 * {@link Role#ADMIN} gets in (checked on every visit, since the signed-in
 * user can change). Everything goes through the {@link NonProfitFacade}:
 * the dashboard numbers and the user accounts.
 */
public class AdminMenuController {
    private final NonProfitFacade facade;
    private final AdminMenuView view;

    public AdminMenuController(NonProfitFacade facade, AdminMenuView view) {
        this.facade = facade;
        this.view = view;
    }

    public void run() {
        if (!facade.isAdmin()) {
            view.showError("Access denied: only an admin can open the admin pages.");
            return;
        }
        boolean running = true;
        while (running) {
            int choice = view.showMenu();
            try {
                switch (choice) {
                    case 1: view.showText("Dashboard", facade.dashboardSummary().toText()); break;
                    case 2: view.showUsers(facade.users().listUsers()); break;
                    case 3: addUser(); break;
                    case 4: editUser(); break;
                    case 5: resetPassword(); break;
                    case 6: deleteUser(); break;
                    case 0: running = false; break;
                    default: view.showError("Please choose a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                view.showError(e.getMessage());
            }
        }
    }

    private void addUser() {
        String username = view.ask("Username");
        String name = view.ask("Full name");
        String password = view.ask("Password (6+ characters)");
        String role = view.ask("Role (admin, finance, staff, volunteer)");
        if (role == null) {
            return;
        }
        User user = facade.users().addUser(username, name, password, Role.fromString(role));
        view.showMessage("Added " + user);
    }

    private void editUser() {
        UserService users = facade.users();
        String username = view.ask("Username");
        User user = users.findUser(username);
        if (user == null) {
            view.showError("No user " + username);
            return;
        }
        String name = view.ask("Full name [" + user.getFullName() + "]");
        String role = view.ask("Role [" + user.getRole() + "]");
        if (role == null) {
            return;
        }
        users.updateUser(username, name.isEmpty() ? user.getFullName() : name,
                role.isEmpty() ? user.getRole() : Role.fromString(role));
        view.showMessage("Updated " + users.findUser(username));
    }

    private void resetPassword() {
        String username = view.ask("Username");
        String password = view.ask("New password (6+ characters)");
        if (password == null) {
            return;
        }
        facade.users().resetPassword(username, password);
        view.showMessage("Password changed for " + username);
    }

    private void deleteUser() {
        String username = view.ask("Username");
        if (username == null) {
            return;
        }
        facade.users().removeUser(username);
        view.showMessage("Deleted " + username);
    }
}
