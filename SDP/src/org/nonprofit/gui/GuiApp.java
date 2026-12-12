package org.nonprofit.gui;

import org.nonprofit.app.SampleData;
import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.app.singleton.DataStore;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.gui.admin.LoginScreen;
import org.nonprofit.gui.common.FxDialogs;
import org.nonprofit.gui.common.Theme;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Starts the JavaFX version of the system: loads the sample data into the
 * {@link DataStore} Singleton (the same model the console {@code App} uses),
 * shows the sign-in screen and then the {@link MainWindow}. Signing out comes
 * back to the sign-in screen; the data stays.
 *
 * <pre>
 * javac --release 17 --module-path lib/javafx-sdk-21/lib --add-modules javafx.controls -d bin $(find src -name "*.java")
 * java --module-path lib/javafx-sdk-21/lib --add-modules javafx.controls -cp bin org.nonprofit.gui.GuiApp
 * </pre>
 */
public class GuiApp extends Application {
    private NonProfitFacade facade;
    private Stage stage;
    private Scene scene;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        facade = NonProfitFacade.create();
        // Like App: the sample data sends its own thank-yous and notices; drop them
        // so the feed starts with what happens in this session.
        SampleData.load(DataStore.getInstance());
        facade.takeDeliveries();
        for (Attendee attendee : facade.events().listAttendees()) {
            attendee.takeNewNotes();
        }

        scene = new Scene(new javafx.scene.layout.Pane(), 1280, 820);
        Theme.apply(scene);
        stage.setTitle(facade.organisation());
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setScene(scene);
        showLogin();
        stage.show();
    }

    private void showLogin() {
        scene.setRoot(new LoginScreen(facade, SampleData.LOGIN_HINT, user -> showMainWindow()).getRoot());
    }

    /** A fresh window each time someone signs in, so the Admin entry matches their role. */
    private void showMainWindow() {
        MainWindow window = new MainWindow(facade, new FxDialogs(stage), () -> {
            facade.logout();
            showLogin();
        });
        window.getFeed().post("Signed in as " + facade.currentUser() + ". Data on file: "
                + facade.donations().getDonors().size() + " donors, "
                + facade.volunteers().listVolunteers().size() + " volunteers, "
                + facade.events().listEvents().size() + " events, "
                + facade.beneficiaries().listBeneficiaries().size() + " beneficiaries.");
        scene.setRoot(window.getRoot());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
