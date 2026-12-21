package org.nonprofit.gui.admin;

import java.util.List;
import java.util.Locale;

import org.nonprofit.app.facade.DashboardSummary;
import org.nonprofit.app.facade.NonProfitFacade;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The admin dashboard: one card per number. All the numbers come from a
 * single call, {@link NonProfitFacade#dashboardSummary()}: the tab does not
 * know which of the five modules each number comes from (FACADE pattern).
 */
public class DashboardTab implements AdminTab {
    private final NonProfitFacade facade;
    private final FlowPane cards = new FlowPane(12, 12);

    public DashboardTab(NonProfitFacade facade) {
        this.facade = facade;
        cards.setId("dashboard-cards");
        cards.setStyle("-fx-padding: 12 0 0 0;");
    }

    @Override
    public String title() {
        return "Dashboard";
    }

    @Override
    public Node content() {
        return cards;
    }

    @Override
    public void refresh() {
        DashboardSummary s = facade.dashboardSummary();
        List<Node> all = List.of(
                card(String.format(Locale.ROOT, "$%,.0f", s.totalRaised()), "raised from " + s.donations()
                        + " donation(s)"),
                card(String.valueOf(s.donors()), "donors"),
                card(String.valueOf(s.volunteers()), "volunteers, " + s.openTasks() + " open task(s)"),
                card(String.valueOf(s.upcomingEvents()), "upcoming events"),
                card(String.valueOf(s.attendees()), "attendees on file"),
                card(String.valueOf(s.beneficiaries()), "beneficiaries"),
                card(String.valueOf(s.openNeeds()), "open needs"),
                card(String.valueOf(s.messagesSent()), "messages sent"),
                card(String.valueOf(s.users()), "system users"));
        // A small coloured bar on each card, cycling through four accents.
        for (int i = 0; i < all.size(); i++) {
            all.get(i).getStyleClass().add("accent-" + (i % 4));
        }
        cards.getChildren().setAll(all);
    }

    private static Node card(String value, String label) {
        Label number = new Label(value);
        number.getStyleClass().add("stat-value");
        Label text = new Label(label);
        text.getStyleClass().add("stat-label");
        Region dot = new Region();
        dot.getStyleClass().add("stat-dot");
        VBox box = new VBox(dot, number, text);
        box.getStyleClass().add("stat-card");
        return box;
    }
}
