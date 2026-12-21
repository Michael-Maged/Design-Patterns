package org.nonprofit.event.state;

import java.util.List;

import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;

/**
 * STATE pattern (ConcreteState): the event is under way. Only check-in is
 * allowed (and finishing it); registration, reminders and edits are closed.
 */
public class OngoingState implements EventState {

    @Override
    public String name() {
        return "Ongoing";
    }

    @Override
    public RegistrationResult register(Event event, Attendee attendee, List<TicketAddOn> addOns) {
        throw new IllegalStateException(event.getName() + " has already started - registration is closed");
    }

    @Override
    public boolean cancelRegistration(Event event, Attendee attendee) {
        throw new IllegalStateException(event.getName() + " has already started - cannot cancel a registration");
    }

    @Override
    public void checkIn(Event event, Attendee attendee) {
        event.markCheckedIn(attendee);
    }

    @Override
    public void sendReminder(Event event) {
        throw new IllegalStateException(event.getName() + " has already started - no reminder sent");
    }

    @Override
    public void edit(Event event, String action) {
        throw new IllegalStateException(event.getName() + " has already started - cannot " + action);
    }

    @Override
    public void open(Event event) {
        throw new IllegalStateException(event.getName() + " has already started - registration is closed");
    }

    @Override
    public void start(Event event) {
        throw new IllegalStateException(event.getName() + " is already under way");
    }

    @Override
    public void finish(Event event) {
        event.setState(new CompletedState());
    }

    @Override
    public void cancel(Event event) {
        throw new IllegalStateException(event.getName() + " is under way - finish it instead of cancelling it");
    }
}
