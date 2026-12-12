package org.nonprofit.gui.admin;

import java.util.function.Consumer;

import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.core.security.User;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The sign-in screen shown before the main window. Signing in goes through
 * {@link NonProfitFacade#login}; on success {@code onSignedIn} gets the user
 * and opens the main window. A wrong username or password is shown under the
 * fields and the password is cleared.
 */
public class LoginScreen {
    private final StackPane root = new StackPane();

    public LoginScreen(NonProfitFacade facade, String hint, Consumer<User> onSignedIn) {
        Label title = new Label(facade.organisation());
        title.getStyleClass().add("screen-title");
        Label subtitle = new Label("Sign in to continue");
        subtitle.getStyleClass().add("screen-subtitle");

        TextField username = new TextField();
        username.setId("login-username");
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setId("login-password");
        password.setPromptText("Password");
        Label error = new Label();
        error.setId("login-error");
        error.getStyleClass().add("login-error");
        error.setWrapText(true);
        Button signIn = new Button("Sign in");
        signIn.setId("login-button");
        signIn.setDefaultButton(true);
        signIn.setMaxWidth(Double.MAX_VALUE);
        Label hintLabel = new Label(hint == null ? "" : hint);
        hintLabel.getStyleClass().add("muted");
        hintLabel.setWrapText(true);

        signIn.setOnAction(e -> {
            try {
                User user = facade.login(username.getText(), password.getText());
                onSignedIn.accept(user);
            } catch (IllegalArgumentException ex) {
                error.setText(ex.getMessage());
                password.clear();
                password.requestFocus();
            }
        });

        VBox card = new VBox(title, subtitle, username, password, signIn, error, hintLabel);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        root.getChildren().add(card);
        root.setAlignment(Pos.CENTER);
        Platform.runLater(username::requestFocus);
    }

    public Parent getRoot() {
        return root;
    }
}
