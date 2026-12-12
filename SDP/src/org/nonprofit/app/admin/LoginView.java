package org.nonprofit.app.admin;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * MVC pattern (view): the console sign-in screen. It prints and reads only;
 * {@link LoginController} decides what happens.
 */
public class LoginView {
    private final Scanner in;
    private final PrintStream out;

    public LoginView(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void showTitle(String organisation, String hint) {
        out.println();
        out.println("========== " + organisation.toUpperCase() + " - SIGN IN ==========");
        if (hint != null) {
            out.println(hint);
        }
    }

    /** @return what was typed, or null if there is no more input */
    public String ask(String prompt) {
        out.print(prompt + ": ");
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    public void showMessage(String message) {
        out.println(">> " + message);
    }

    public void showError(String message) {
        out.println("!! " + message);
    }
}
