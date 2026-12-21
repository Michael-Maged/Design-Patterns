package org.nonprofit.event.state;

import java.util.List;

import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;

/**
 * STATE pattern (ConcreteState): the event is over and read-only. Only the
 * attendance report and certificates can still be produced; every change is
 * refused with the default message ("... is completed - cannot ...").
 */
public class CompletedState implements EventState {

    @Override
    public String name() {
        return "Completed";
    }

    @Override
    public RegistrationResult register(Event event, Attendee attendee, List<TicketAddOn> addOns) {
        throw new IllegalStateException(event.getName() + " is completed - registration is closed");
    }

    @Override
    public void start(Event event) {
        throw new IllegalStateException(event.getName() + " is completed - it has already taken place");
    }

    @Override
    public void finish(Event event) {
        throw new IllegalStateException(event.getName() + " is already completed");
    }
}
