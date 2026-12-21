package org.nonprofit.gui.admin;

import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.core.security.User;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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
    private static final Pattern ACCOUNT = Pattern.compile("([A-Za-z0-9_.-]+)/([^\\s,]+)");

    private final HBox root = new HBox();

    public LoginScreen(NonProfitFacade facade, String hint, Consumer<User> onSignedIn) {
        Label title = new Label("Welcome back");
        title.getStyleClass().add("screen-title");
        title.setWrapText(true);
        Label subtitle = new Label("Sign in to " + facade.organisation());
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
        // The sample accounts from the hint become buttons that fill in the form.
        FlowPane accounts = new FlowPane(6, 6);
        Matcher match = ACCOUNT.matcher(hint == null ? "" : hint);
        while (match.find()) {
            String name = match.group(1);
            String pass = match.group(2);
            Button chip = new Button(name);
            chip.setId("login-sample-" + name);
            chip.getStyleClass().add("chip");
            chip.setOnAction(e -> {
                username.setText(name);
                password.setText(pass);
                password.requestFocus();
            });
            accounts.getChildren().add(chip);
        }
        Label hintLabel = new Label(accounts.getChildren().isEmpty()
                ? (hint == null ? "" : hint) : "Try a sample account:");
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

        VBox card = new VBox(title, subtitle, username, password, signIn, error, hintLabel, accounts);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        StackPane formSide = new StackPane(card);
        formSide.setAlignment(Pos.CENTER);
        formSide.getStyleClass().add("login-root");
        HBox.setHgrow(formSide, Priority.ALWAYS);

        // Left side: the organisation's name on a coloured panel.
        Label brandTitle = new Label(facade.organisation());
        brandTitle.getStyleClass().add("login-brand-title");
        Label brandText = new Label("One place for donations, volunteers, events, beneficiaries and communication.");
        brandText.getStyleClass().add("login-brand-text");
        VBox points = new VBox(8, point("Track every donation and donor"), point("Plan events and staff them"),
                point("Reach everyone by e-mail, SMS or post"));
        VBox brand = new VBox(14, brandTitle, brandText, points);
        brand.getStyleClass().add("login-brand");
        brand.setPrefWidth(460);
        brand.setMinWidth(380);

        root.getChildren().addAll(brand, formSide);
        Platform.runLater(username::requestFocus);
    }

    private static Label point(String text) {
        Label label = new Label("\u2713  " + text);
        label.getStyleClass().add("login-brand-point");
        return label;
    }

    public Parent getRoot() {
        return root;
    }
}
