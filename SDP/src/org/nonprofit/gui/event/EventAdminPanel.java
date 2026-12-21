package org.nonprofit.gui.event;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.nonprofit.event.observer.Event;
import org.nonprofit.gui.common.Ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * MVC pattern (view): the Events admin tab. A table of every event with its
 * current state and buttons that force a state change (Open / Start / Finish /
 * Cancel) on the selected event. It never calls a service;
 * {@link EventAdminTab} (the controller) tells it what to show and what the
 * buttons do.
 */
public class EventAdminPanel {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Button open = Ui.button("Open", "event-admin-open");
    private final Button start = Ui.button("Start", "event-admin-start");
    private final Button finish = Ui.button("Finish", "event-admin-finish");
    private final Button cancel = Ui.button("Cancel event", "event-admin-cancel");
    private final Button refresh = Ui.button("Refresh", "event-admin-refresh");
    private final TableView<Event> events = Ui.table("event-admin-table", "No events yet");
    private final Label counts = new Label();
    private final Label status = Ui.statusBar("event-admin-status");
    private final VBox root;

    public EventAdminPanel() {
        events.getColumns().add(Ui.column("ID", 60, Event::getId));
        events.getColumns().add(Ui.column("Type", 90, Event::getType));
        events.getColumns().add(Ui.column("Name", 220, Event::getName));
        events.getColumns().add(Ui.column("Date and time", 140, e -> e.getDateTime().format(DATE_TIME)));
        events.getColumns().add(Ui.column("Registered", 80, e -> e.getAttendees().size() + "/" + e.getCapacity()));
        events.getColumns().add(Ui.column("Waitlist", 70, e -> e.getWaitlist().size()));
        events.getColumns().add(Ui.column("State", 100, e -> e.getState().name()));
        counts.setId("event-admin-counts");
        counts.getStyleClass().add("muted");

        Node section = Ui.section("Events and their state (State pattern)",
                Ui.toolbar(open, start, finish, cancel, Ui.gap(), refresh, Ui.spacer(), counts), events);
        VBox.setVgrow(section, Priority.ALWAYS);
        root = new VBox(10, section, status);
        root.setStyle("-fx-padding: 12 0 0 0;");
    }

    public void onOpen(Runnable action) { open.setOnAction(e -> action.run()); }
    public void onStart(Runnable action) { start.setOnAction(e -> action.run()); }
    public void onFinish(Runnable action) { finish.setOnAction(e -> action.run()); }
    public void onCancel(Runnable action) { cancel.setOnAction(e -> action.run()); }
    public void onRefresh(Runnable action) { refresh.setOnAction(e -> action.run()); }

    public void showEvents(List<Event> rows, String summary) {
        Ui.show(events, rows, Event::getId);
        events.refresh(); // the state of a kept row may have changed
        counts.setText(summary);
    }

    /** @return the selected event, or null */
    public Event selectedEvent() {
        return events.getSelectionModel().getSelectedItem();
    }

    public boolean selectEvent(String id) {
        return Ui.select(events, Event::getId, id);
    }

    public void showStatus(String text) {
        status.setText(text);
    }

    public Node getRoot() {
        return root;
    }
}
