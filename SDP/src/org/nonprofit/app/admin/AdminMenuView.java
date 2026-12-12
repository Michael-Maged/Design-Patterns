package org.nonprofit.app.admin;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import org.nonprofit.core.security.User;

/**
 * MVC pattern (view): the console admin pages (dashboard and users).
 * Prints and reads only; {@link AdminMenuController} decides.
 */
public class AdminMenuView {
    private final Scanner in;
    private final PrintStream out;

    public AdminMenuView(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /** Returns the number chosen, -1 if it is not a number and 0 if there is no more input. */
    public int showMenu() {
        String[] options = {"Dashboard", "List users", "Add user", "Edit user (name, role)",
            "Reset a password", "Delete user"};
        out.println();
        out.println("------------- ADMIN -------------");
        for (int i = 0; i < options.length; i++) {
            out.printf("%2d. %s%n", i + 1, options[i]);
        }
        out.println(" 0. Back");
        out.print("Choose: ");
        if (!in.hasNextLine()) {
            return 0;
        }
        try {
            return Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** @return what was typed (may be empty), or null if there is no more input */
    public String ask(String prompt) {
        out.print(prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    public void showText(String title, String text) {
        out.println("== " + title + " ==");
        out.println(text);
    }

    public void showUsers(List<User> users) {
        out.printf("%-14s %-24s %s%n", "USERNAME", "NAME", "ROLE");
        for (User user : users) {
            out.printf("%-14s %-24s %s%n", user.getUsername(), user.getFullName(), user.getRole());
        }
    }

    public void showMessage(String message) {
        out.println(">> " + message);
    }

    public void showError(String message) {
        out.println("!! " + message);
    }
}
