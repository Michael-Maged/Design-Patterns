package org.nonprofit.event.state;

import java.time.LocalDateTime;
import java.util.List;

import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;

/**
 * STATE pattern (State, the interface): what an {@link Event} allows depends
 * on its status. Each status is its own class ({@link DraftState},
 * {@link OpenState}, {@link FullState}, {@link OngoingState},
 * {@link CompletedState}, {@link CancelledState}); the event (the Context)
 * forwards every call here and a state moves the event on with
 * {@code event.setState(...)}.
 *
 * Every operation is refused by default with the message
 * "&lt;event&gt; is &lt;state&gt; - cannot &lt;action&gt;"; each concrete state overrides
 * only what it allows (or gives a more specific message), so a new status
 * (say Postponed) is one new class instead of edits in every method.
 */
public interface EventState {

    /** The status shown in the lists: "Draft", "Open", "Full", "Ongoing", "Completed" or "Cancelled". */
    String name();

    /** True while the event is published and has not started (Open or Full). */
    default boolean upcoming() {
        return false;
    }

    // ---- Registration ----

    /** Registers the person, puts them on the waitlist, or says they already are on one. */
    default RegistrationResult register(Event event, Attendee attendee, List<TicketAddOn> addOns) {
        throw refuse(event, "register anyone");
    }

    /** Throws the refusal for registering, without registering anyone (used to check before asking for details). */
    default void requireRegistrationOpen(Event event) {
        register(event, null, List.of());
    }

    /** @return false if the person was neither registered nor waitlisted */
    default boolean cancelRegistration(Event event, Attendee attendee) {
        throw refuse(event, "cancel a registration");
    }

    default void checkIn(Event event, Attendee attendee) {
        throw refuse(event, "check anyone in");
    }

    default void sendReminder(Event event) {
        throw refuse(event, "send a reminder");
    }

    /** Throws unless a change to the event's details is allowed. @param action e.g. "rename it" */
    default void edit(Event event, String action) {
        throw refuse(event, action);
    }

    // ---- Moving between states ----

    default void open(Event event) {
        throw refuse(event, "open it");
    }

    default void start(Event event) {
        throw refuse(event, "start it");
    }

    default void finish(Event event) {
        throw refuse(event, "finish it");
    }

    default void cancel(Event event) {
        throw refuse(event, "cancel it");
    }

    // ---- Housekeeping the Context triggers ----

    /** The capacity or the registrations changed: Open and Full may need to swap. */
    default void occupancyChanged(Event event) {
    }

    /** The clock moved: an Open or Full event whose time has come becomes Ongoing. */
    default void clockTick(Event event, LocalDateTime now) {
    }

    /** "Winter Gala is draft - cannot register anyone". */
    default IllegalStateException refuse(Event event, String action) {
        return new IllegalStateException(event.getName() + " is " + name().toLowerCase() + " - cannot " + action);
    }
}
