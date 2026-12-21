package org.nonprofit.event.state;

import java.time.LocalDateTime;
import java.util.List;

import org.nonprofit.event.decorator.Ticket;
import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.model.RegistrationResult.Status;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;

/**
 * STATE pattern (ConcreteState): open for registration. People can register,
 * the event can be edited, reminded and cancelled. When the last seat is
 * taken it moves to {@link FullState}. Check-in is allowed too, so doors can
 * open before the official start.
 */
public class OpenState implements EventState {

    @Override
    public String name() {
        return "Open";
    }

    @Override
    public boolean upcoming() {
        return true;
    }

    @Override
    public RegistrationResult register(Event event, Attendee attendee, List<TicketAddOn> addOns) {
        if (event.isRegistered(attendee)) {
            return RegistrationResult.of(Status.ALREADY_REGISTERED);
        }
        if (event.isWaitlisted(attendee)) {
            return RegistrationResult.of(Status.ALREADY_WAITLISTED);
        }
        Ticket ticket = event.issueTicket(attendee, addOns);
        event.seat(attendee, ticket);
        event.occupancyChanged();
        return RegistrationResult.registered(ticket);
    }

    @Override
    public void requireRegistrationOpen(Event event) {
        // Open: nothing to refuse.
    }

    @Override
    public boolean cancelRegistration(Event event, Attendee attendee) {
        if (event.removeFromWaitlist(attendee)) {
            return true;
        }
        if (event.removeRegistration(attendee) == null) {
            return false;
        }
        event.occupancyChanged();
        return true;
    }

    @Override
    public void checkIn(Event event, Attendee attendee) {
        event.markCheckedIn(attendee);
    }

    @Override
    public void sendReminder(Event event) {
        event.announceReminder();
    }

    @Override
    public void edit(Event event, String action) {
        // Allowed.
    }

    @Override
    public void open(Event event) {
        throw new IllegalStateException(event.getName() + " is already open");
    }

    @Override
    public void start(Event event) {
        event.setState(new OngoingState());
    }

    @Override
    public void finish(Event event) {
        throw new IllegalStateException(event.getName() + " is open - start it before finishing it");
    }

    @Override
    public void cancel(Event event) {
        event.setState(new CancelledState());
        event.announceCancellation();
    }

    @Override
    public void occupancyChanged(Event event) {
        if (event.isFull()) {
            event.setState(new FullState());
        }
    }

    @Override
    public void clockTick(Event event, LocalDateTime now) {
        if (!event.getDateTime().isAfter(now)) {
            event.setState(new OngoingState());
        }
    }
}
