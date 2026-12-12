package org.nonprofit.app.admin;

import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.core.security.User;

/**
 * MVC pattern (controller): asks for a username and password until they
 * match, up to {@link #MAX_ATTEMPTS} times. Signing in goes through the
 * {@link NonProfitFacade}, which keeps the user in the {@code Session}.
 */
public class LoginController {
    public static final int MAX_ATTEMPTS = 3;

    private final NonProfitFacade facade;
    private final LoginView view;
    private final String hint;

    /** @param hint a line shown under the title (e.g. the sample accounts), or null */
    public LoginController(NonProfitFacade facade, LoginView view, String hint) {
        this.facade = facade;
        this.view = view;
        this.hint = hint;
    }

    /** @return the signed-in user, or null after too many wrong tries or when the input ends */
    public User run() {
        view.showTitle(facade.organisation(), hint);
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String username = view.ask("Username");
            if (username == null) {
                return null;
            }
            String password = view.ask("Password");
            if (password == null) {
                return null;
            }
            try {
                User user = facade.login(username, password);
                view.showMessage("Welcome, " + user.getFullName() + " (" + user.getRole() + ").");
                return user;
            } catch (IllegalArgumentException e) {
                int left = MAX_ATTEMPTS - attempt;
                view.showError(e.getMessage() + (left > 0 ? " - " + left + " tr" + (left == 1 ? "y" : "ies")
                        + " left." : "."));
            }
        }
        view.showError("Too many wrong tries.");
        return null;
    }
}
