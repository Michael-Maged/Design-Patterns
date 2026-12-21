package org.nonprofit.event.state;

import java.util.List;

import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;

/**
 * STATE pattern (ConcreteState): the event was cancelled. Everything is
 * refused with the messages the service gave before the pattern was added
 * ("... is cancelled", "... is cancelled - cannot rename it").
 */
public class CancelledState implements EventState {

    @Override
    public String name() {
        return "Cancelled";
    }

    @Override
    public RegistrationResult register(Event event, Attendee attendee, List<TicketAddOn> addOns) {
        throw new IllegalStateException(event.getName() + " is cancelled");
    }

    @Override
    public void cancel(Event event) {
        throw refuse(event, "cancel it again");
    }
}
