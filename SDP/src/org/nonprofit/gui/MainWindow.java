package org.nonprofit.gui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.core.security.User;
import org.nonprofit.gui.admin.AdminPanel;
import org.nonprofit.gui.admin.AdminTab;
import org.nonprofit.gui.admin.DashboardTab;
import org.nonprofit.gui.admin.UsersTab;
import org.nonprofit.gui.beneficiary.BeneficiaryAdminTab;
import org.nonprofit.gui.beneficiary.BeneficiaryGuiController;
import org.nonprofit.gui.common.Dialogs;
import org.nonprofit.gui.common.NotificationFeed;
import org.nonprofit.gui.communication.CommunicationAdminTab;
import org.nonprofit.gui.communication.CommunicationGuiController;
import org.nonprofit.gui.donation.DonationAdminTab;
import org.nonprofit.gui.donation.DonationGuiController;
import org.nonprofit.gui.event.EventAdminTab;
import org.nonprofit.gui.event.EventGuiController;
import org.nonprofit.gui.volunteer.VolunteerAdminTab;
import org.nonprofit.gui.volunteer.VolunteerGuiController;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The main window (MVC view of the whole GUI, like the console main menu):
 * a sidebar with the five modules (and Admin, for an admin only), the
 * selected screen in the middle and the notification feed at the bottom.
 *
 * Everything is reached through the {@link NonProfitFacade} (FACADE
 * pattern): each module screen is its own View + Controller over the module
 * service the facade hands out, and the admin tabs use the facade for the
 * dashboard and the user accounts. This class only puts them in the window.
 */
public class MainWindow {
    private final BorderPane root = new BorderPane();
    /** The area right of the sidebar: the open screen with the notifications under it. */
    private final BorderPane main = new BorderPane();
    private final VBox sidebar = new VBox();
    private final ToggleGroup sidebarGroup = new ToggleGroup();
    private final NotificationFeed feed = new NotificationFeed();
    private final Map<String, Node> screens = new LinkedHashMap<>();
    private final Map<String, Runnable> onShow = new LinkedHashMap<>();
    private final Map<String, ToggleButton> buttons = new LinkedHashMap<>();
    private final Supplier<List<String>> deliveries;

    /** @param onSignOut run when the user presses "Sign out" (the app goes back to the sign-in screen) */
    public MainWindow(NonProfitFacade facade, Dialogs dialogs, Runnable onSignOut) {
        // What Communication sent (e-mails, SMS, posts) since the last action; each screen moves it to the feed.
        deliveries = facade::takeDeliveries;
        buildSidebar(facade.organisation());

        // ===================== MODULE SCREENS =====================
        // One entry per module, in sidebar order:  addModule("<Name>", controller.getPanel(), controller::refresh);
        DonationGuiController donations = new DonationGuiController(
                facade.donations(), dialogs, feed, deliveries);
        addModule("Donations", donations.getPanel(), donations::refresh);
        VolunteerGuiController volunteers = new VolunteerGuiController(
                facade.volunteers(), dialogs, feed, deliveries);
        addModule("Volunteers", volunteers.getPanel(), volunteers::refresh);
        EventGuiController events = new EventGuiController(
                facade.events(), dialogs, feed, deliveries);
        addModule("Events", events.getPanel(), events::refresh);
        BeneficiaryGuiController beneficiaries = new BeneficiaryGuiController(
                facade.beneficiaries(), facade.beneficiaryHistory(), dialogs, feed, deliveries);
        addModule("Beneficiaries", beneficiaries.getPanel(), beneficiaries::refresh);
        CommunicationGuiController communication = new CommunicationGuiController(
                facade.communication(), dialogs, feed, deliveries,
                facade::membersOf, facade::findPerson, facade::eventAudience, facade.organisation());
        addModule("Communication", communication.getPanel(), communication::refresh);
        // ==========================================================

        if (facade.isAdmin()) {
            // ===================== ADMIN TABS =====================
            // Each student adds their module's admin tab here (a class that implements AdminTab):
            //     adminTabs.add(new DonationAdminTab(facade.donations(), dialogs));
            List<AdminTab> adminTabs = new ArrayList<>();
            adminTabs.add(new DashboardTab(facade));
            adminTabs.add(new UsersTab(facade, dialogs));
            adminTabs.add(new VolunteerAdminTab(facade.volunteers(), dialogs));
            adminTabs.add(new CommunicationAdminTab(facade.communication(), dialogs));
            adminTabs.add(new DonationAdminTab(facade::donationAuditLog, facade::deniedDonationAttempts, dialogs));
            adminTabs.add(new BeneficiaryAdminTab(facade.beneficiaryHistory(), facade::beneficiaryHistoryLog, dialogs));
            adminTabs.add(new EventAdminTab(facade::eventsForAdmin, facade::openEvent, facade::startEvent,
                    facade::finishEvent, facade::cancelEvent, dialogs));
            // ======================================================
            AdminPanel admin = new AdminPanel(adminTabs);
            addModule("Admin", admin.getRoot(), admin::refresh);
        }

        addSignedIn(facade.currentUser(), onSignOut);

        // Collapsible, so the notifications can be tucked away to give the screen more room.
        TitledPane feedBox = new TitledPane("Notifications (e-mails, SMS, posts, attendee notes)", feed.getView());
        feedBox.setId("notification-pane");
        feedBox.setExpanded(true);
        feedBox.getStyleClass().add("feed-box");

        root.setLeft(sidebar);
        main.setBottom(feedBox);
        root.setCenter(main);
        select(screens.keySet().iterator().next());
    }

    private void buildSidebar(String organisation) {
        Label letter = new Label(organisation.isBlank() ? "N" : organisation.substring(0, 1).toUpperCase(Locale.ROOT));
        letter.getStyleClass().add("brand-badge-text");
        StackPane badge = new StackPane(letter);
        badge.getStyleClass().add("brand-badge");
        Label name = new Label(organisation);
        name.getStyleClass().add("app-name");
        Label tagline = new Label("Non-profit management");
        tagline.getStyleClass().add("app-tagline");
        VBox titles = new VBox(1, name, tagline);
        HBox brand = new HBox(badge, titles);
        brand.getStyleClass().add("brand-row");
        Label heading = new Label("MENU");
        heading.getStyleClass().add("nav-heading");
        sidebar.getChildren().addAll(brand, heading);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(214);
        sidebar.setMinWidth(214);
    }

    /** Who is signed in and a "Sign out" button, at the bottom of the sidebar. */
    private void addSignedIn(User user, Runnable onSignOut) {
        Region push = new Region();
        VBox.setVgrow(push, Priority.ALWAYS);
        String fullName = user == null ? "" : user.getFullName();
        Label initial = new Label(fullName.isBlank() ? "?" : fullName.substring(0, 1).toUpperCase(Locale.ROOT));
        initial.getStyleClass().add("avatar-text");
        StackPane avatar = new StackPane(initial);
        avatar.getStyleClass().add("avatar");
        Label who = new Label(fullName);
        who.setId("signed-in-user");
        who.getStyleClass().add("signed-in");
        Label role = new Label(user == null ? "" : String.valueOf(user.getRole()));
        role.getStyleClass().add("signed-in-role");
        HBox chip = new HBox(avatar, new VBox(1, who, role));
        chip.getStyleClass().add("user-chip");
        Button signOut = new Button("Sign out");
        signOut.setId("sign-out");
        signOut.getStyleClass().add("sign-out");
        signOut.setMaxWidth(Double.MAX_VALUE);
        signOut.setOnAction(e -> onSignOut.run());
        VBox.setMargin(signOut, new Insets(6, 0, 0, 0));
        sidebar.getChildren().addAll(push, chip, signOut);
    }

    /** A small symbol in front of each sidebar entry. */
    private static String iconFor(String name) {
        return switch (name) {
            case "Donations" -> "\u2665";
            case "Volunteers" -> "\u263A";
            case "Events" -> "\u25A6";
            case "Beneficiaries" -> "\u2726";
            case "Communication" -> "\u2709";
            case "Admin" -> "\u2699";
            default -> "\u2022";
        };
    }

    /** @param refresh run every time the screen is opened, so it shows changes made on other screens */
    private void addModule(String name, Node screen, Runnable refresh) {
        ToggleButton button = new ToggleButton(name);
        Label icon = new Label(iconFor(name));
        icon.getStyleClass().add("nav-icon");
        button.setGraphic(icon);
        button.setId("nav-" + name.toLowerCase(Locale.ROOT));
        button.setToggleGroup(sidebarGroup);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> select(name));
        sidebar.getChildren().add(button);
        screens.put(name, screen);
        onShow.put(name, refresh);
        buttons.put(name, button);
    }

    /** Opens a screen by its sidebar name, e.g. "Volunteers" or "Admin". */
    public void select(String name) {
        Node screen = screens.get(name);
        if (screen == null) {
            throw new IllegalArgumentException("No module " + name);
        }
        // A toggle button can be clicked off; keep the open screen's button pressed.
        buttons.get(name).setSelected(true);
        onShow.get(name).run();
        main.setCenter(screen);
        feed.postAll(deliveries.get());
    }

    public Parent getRoot() {
        return root;
    }

    public NotificationFeed getFeed() {
        return feed;
    }
}
