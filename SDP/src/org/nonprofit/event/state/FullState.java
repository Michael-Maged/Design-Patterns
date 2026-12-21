package org.nonprofit.event.state;

import java.time.LocalDateTime;
import java.util.List;

import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.model.RegistrationResult.Status;
import org.nonprofit.event.model.WaitlistEntry;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;

/**
 * STATE pattern (ConcreteState): every seat is taken. New people go on the
 * waitlist. When someone cancels or the capacity grows the waitlist is
 * promoted into the free seats and, if seats are still free, the event moves
 * back to {@link OpenState}.
 */
public class FullState implements EventState {

    @Override
    public String name() {
        return "Full";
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
        int position = event.addToWaitlist(new WaitlistEntry(attendee, addOns));
        return RegistrationResult.waitlisted(position);
    }

    @Override
    public void requireRegistrationOpen(Event event) {
        // Full: people can still join the waitlist.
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
        throw new IllegalStateException(event.getName() + " is already open (and full)");
    }

    @Override
    public void start(Event event) {
        event.setState(new OngoingState());
    }

    @Override
    public void finish(Event event) {
        throw new IllegalStateException(event.getName() + " is full - start it before finishing it");
    }

    @Override
    public void cancel(Event event) {
        event.setState(new CancelledState());
        event.announceCancellation();
    }

    @Override
    public void occupancyChanged(Event event) {
        event.promoteFromWaitlist();
        if (!event.isFull()) {
            event.setState(new OpenState());
        }
    }

    @Override
    public void clockTick(Event event, LocalDateTime now) {
        if (!event.getDateTime().isAfter(now)) {
            event.setState(new OngoingState());
        }
    }
}
