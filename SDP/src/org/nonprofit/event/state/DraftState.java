package org.nonprofit.event.state;

import java.util.List;

import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;

/**
 * STATE pattern (ConcreteState): a new event that is still being prepared.
 * It can be edited, opened for registration or cancelled. Nobody can register yet.
 */
public class DraftState implements EventState {

    @Override
    public String name() {
        return "Draft";
    }

    @Override
    public RegistrationResult register(Event event, Attendee attendee, List<TicketAddOn> addOns) {
        throw new IllegalStateException(event.getName() + " is a draft - it is not open for registration yet");
    }

    @Override
    public void edit(Event event, String action) {
        // Allowed.
    }

    @Override
    public void open(Event event) {
        event.setState(new OpenState());
    }

    @Override
    public void start(Event event) {
        throw new IllegalStateException(event.getName() + " is a draft - open it first");
    }

    @Override
    public void finish(Event event) {
        throw new IllegalStateException(event.getName() + " is a draft - it has not started");
    }

    @Override
    public void cancel(Event event) {
        event.setState(new CancelledState());
        event.announceCancellation();
    }
}
