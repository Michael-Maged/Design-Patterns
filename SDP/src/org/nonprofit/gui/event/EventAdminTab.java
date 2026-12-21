package org.nonprofit.gui.event;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.nonprofit.event.observer.Event;
import org.nonprofit.gui.admin.AdminTab;
import org.nonprofit.gui.common.Dialogs;

import javafx.scene.Node;

/**
 * MVC pattern (controller) for the Events admin tab.
 *
 * STATE pattern in the GUI: lists every event with its current state and
 * forces a change on the selected one (Open / Start / Finish / Cancel). The
 * tab does not decide what is allowed: it asks the event, and the event's
 * current state either changes it or refuses with its own message (for
 * example "... is completed - cannot cancel it"), which is shown in a dialog.
 *
 * It reaches the events only through the facade
 * ({@code facade::eventsForAdmin}, {@code facade::openEvent} ...).
 */
public class EventAdminTab implements AdminTab {
    private final Supplier<List<Event>> events;
    private final Consumer<String> open;
    private final Consumer<String> start;
    private final Consumer<String> finish;
    private final Consumer<String> cancel;
    private final Dialogs dialogs;
    private final EventAdminPanel panel = new EventAdminPanel();

    /**
     * @param events every event, oldest first
     * @param open   Draft to Open, given an event id
     * @param start  Open or Full to Ongoing
     * @param finish Ongoing to Completed
     * @param cancel Draft, Open or Full to Cancelled (tells the people registered)
     */
    public EventAdminTab(Supplier<List<Event>> events, Consumer<String> open, Consumer<String> start,
            Consumer<String> finish, Consumer<String> cancel, Dialogs dialogs) {
        this.events = events;
        this.open = open;
        this.start = start;
        this.finish = finish;
        this.cancel = cancel;
        this.dialogs = dialogs;
        panel.onOpen(() -> change("opened", open));
        panel.onStart(() -> change("started", start));
        panel.onFinish(() -> change("finished", finish));
        panel.onCancel(() -> change("cancelled", cancel));
        panel.onRefresh(this::refresh);
    }

    @Override
    public String title() {
        return "Events";
    }

    @Override
    public Node content() {
        return panel.getRoot();
    }

    @Override
    public void refresh() {
        try {
            List<Event> all = events.get();
            panel.showEvents(all, all.size() + " event(s)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            dialogs.error(e.getMessage());
        }
    }

    private void change(String verb, Consumer<String> action) {
        Event event = panel.selectedEvent();
        if (event == null) {
            dialogs.error("Select an event first.");
            return;
        }
        String before = event.getState().name();
        try {
            action.accept(event.getId());
            panel.showStatus(event.getId() + " " + event.getName() + " " + verb + ": " + before + " -> "
                    + event.getState().name() + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            // The current state's refusal, e.g. "X is completed - cannot cancel it".
            dialogs.error(e.getMessage());
            panel.showStatus("Refused: " + e.getMessage());
        }
        refresh();
        panel.selectEvent(event.getId());
    }
}
