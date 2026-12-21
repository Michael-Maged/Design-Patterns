package org.nonprofit.event.observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.nonprofit.core.model.Audience;
import org.nonprofit.core.observer.EventBus;
import org.nonprofit.core.observer.SystemEvent;
import org.nonprofit.core.observer.SystemEventType;
import org.nonprofit.event.decorator.BasicTicket;
import org.nonprofit.event.decorator.Ticket;
import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.EventService;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.model.WaitlistEntry;
import org.nonprofit.event.simplefactory.EventFactory;
import org.nonprofit.event.simplefactory.EventType;
import org.nonprofit.event.state.CancelledState;
import org.nonprofit.event.state.DraftState;
import org.nonprofit.event.state.EventState;

/**
 * Base class for all events.
 *
 * OBSERVER pattern - Subject (implements {@link EventSubject}): registered
 * attendees and other {@link EventObserver}s are notified through
 * {@link #notifyObservers} whenever the event is rescheduled, relocated,
 * cancelled or a reminder goes out.
 *
 * STATE pattern (Context): holds the current {@link EventState} (Draft, Open,
 * Full, Ongoing, Completed or Cancelled) and delegates registration,
 * check-in, reminders, edits, cancelling and the Open / Start / Finish
 * changes to it. The states change it with {@link #setState}; this class has
 * no cancelled flag and no status if-checks of its own.
 *
 * Concrete types are created only through {@link EventFactory}. A new event
 * starts as a Draft; {@link EventService} opens it for registration.
 */
public abstract class Event implements Audience, EventSubject {
    static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String id;
    private String name;
    private LocalDateTime dateTime;
    private String location;
    private int capacity;
    private double baseTicketPrice;
    /** STATE pattern: what this event allows right now. */
    private EventState state = new DraftState();

    private final Map<Attendee, Ticket> registrations = new LinkedHashMap<>();
    private final Deque<WaitlistEntry> waitlist = new ArrayDeque<>();
    private final Set<Attendee> checkedIn = new LinkedHashSet<>();
    private final List<EventObserver> observers = new ArrayList<>();

    protected Event(String id, String name, LocalDateTime dateTime, String location, int capacity,
                    double baseTicketPrice) {
        validateDetails(name, dateTime, location, capacity);
        requirePrice(baseTicketPrice);
        this.id = id;
        this.name = name;
        this.dateTime = dateTime;
        this.location = location;
        this.capacity = capacity;
        this.baseTicketPrice = baseTicketPrice;
    }

    /**
     * Checks the details every event needs. {@link EventFactory} calls this
     * before taking the next ID number, so a rejected event does not use one up.
     */
    public static void validateDetails(String name, LocalDateTime dateTime, String location, int capacity) {
        requireName(name);
        requireDateTime(dateTime);
        requireLocation(location);
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
    }

    private static String requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Event name is required");
        }
        return name;
    }

    private static LocalDateTime requireDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Event date and time are required");
        }
        return dateTime;
    }

    private static String requireLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Event location is required");
        }
        return location;
    }

    private static double requirePrice(double price) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            throw new IllegalArgumentException("Ticket price must be a non-negative number");
        }
        return price;
    }

    // ---- State pattern: the Context delegates to the current state ----

    /** The current state (its {@code name()} is the status shown in the lists). */
    public EventState getState() { return state; }

    /** Called by the states to move the event to its next state. */
    public void setState(EventState newState) {
        if (newState == null) {
            throw new IllegalArgumentException("State is required");
        }
        this.state = newState;
    }

    /** Draft to Open: registration starts. */
    public void open() { state.open(this); }

    /** Open or Full to Ongoing: the event begins and only check-in is allowed. */
    public void start() { state.start(this); }

    /** Ongoing to Completed: the event is over and read-only. */
    public void finish() { state.finish(this); }

    public RegistrationResult register(Attendee attendee, List<TicketAddOn> addOns) {
        return state.register(this, attendee, addOns);
    }

    /** @return false if the attendee was neither registered nor waitlisted */
    public boolean cancelRegistration(Attendee attendee) {
        return state.cancelRegistration(this, attendee);
    }

    public void checkIn(Attendee attendee) {
        state.checkIn(this, attendee);
    }

    /** Throws the state's error message if a change to the event is not allowed now. */
    public void requireEditable(String action) {
        state.edit(this, action);
    }

    /** Throws the state's error message if nobody can register (or join the waitlist) now. */
    public void requireRegistrationOpen() {
        state.requireRegistrationOpen(this);
    }

    /** Tells the state the capacity or the registrations changed, so it can move Open and Full. */
    public void occupancyChanged() {
        state.occupancyChanged(this);
    }

    /** An Open or Full event whose start time has passed at {@code now} becomes Ongoing. */
    public void syncWithClock(LocalDateTime now) {
        state.clockTick(this, now);
    }

    public abstract EventType getType();

    /** Type-specific information shown in {@link #summary()}. */
    protected abstract String details();

    // ---- Observer: subject operations ----

    @Override
    public void registerObserver(EventObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(EventObserver observer) {
        observers.remove(observer);
    }

    protected void notifyObservers(EventChange change, String message) {
        // Copy so an observer may remove itself while being notified.
        for (EventObserver observer : List.copyOf(observers)) {
            observer.update(this, change, message);
        }
    }

    // ---- State changes that trigger notifications ----

    public void reschedule(LocalDateTime newDateTime) {
        requireDateTime(newDateTime);
        requireEditable("reschedule it");
        LocalDateTime old = dateTime;
        dateTime = newDateTime;
        notifyObservers(EventChange.RESCHEDULED,
                "moved from " + old.format(DISPLAY_FORMAT) + " to " + newDateTime.format(DISPLAY_FORMAT));
    }

    public void relocate(String newLocation) {
        requireLocation(newLocation);
        requireEditable("relocate it");
        String old = location;
        location = newLocation;
        notifyObservers(EventChange.RELOCATED, "moved from " + old + " to " + newLocation);
    }

    /** Cancels the event if its state allows it (Draft, Open or Full). */
    public void cancel() {
        state.cancel(this);
    }

    /**
     * Called by the states that cancel: tells everyone registered (through the
     * observers). People on the waitlist are not observers, so each is told
     * directly, and the waitlist is then cleared - nobody can be promoted into
     * a cancelled event.
     */
    public void announceCancellation() {
        notifyObservers(EventChange.CANCELLED, "has been cancelled");
        for (WaitlistEntry entry : List.copyOf(waitlist)) {
            entry.attendee().update(this, EventChange.CANCELLED,
                    "has been cancelled - you have been removed from the waitlist");
        }
        waitlist.clear();
    }

    /** Sends a reminder if the state allows it (Open or Full). */
    public void remind() {
        state.sendReminder(this);
    }

    /** Called by the states that allow reminders. */
    public void announceReminder() {
        notifyObservers(EventChange.REMINDER,
                "starts " + dateTime.format(DISPLAY_FORMAT) + " at " + location);
    }

    // ---- Registration bookkeeping (driven by EventService) ----

    public boolean isFull() {
        return registrations.size() >= capacity;
    }

    public boolean isRegistered(Attendee attendee) {
        return registrations.containsKey(attendee);
    }

    public boolean isWaitlisted(Attendee attendee) {
        return waitlist.stream().anyMatch(e -> e.attendee().equals(attendee));
    }

    public void addRegistration(Attendee attendee, Ticket ticket) {
        registrations.put(attendee, ticket);
        registerObserver(attendee);
    }

    public Ticket removeRegistration(Attendee attendee) {
        checkedIn.remove(attendee);
        removeObserver(attendee);
        return registrations.remove(attendee);
    }

    /** @return the 1-based position on the waitlist */
    public int addToWaitlist(WaitlistEntry entry) {
        waitlist.addLast(entry);
        return waitlist.size();
    }

    public WaitlistEntry pollWaitlist() {
        return waitlist.pollFirst();
    }

    public boolean removeFromWaitlist(Attendee attendee) {
        return waitlist.removeIf(e -> e.attendee().equals(attendee));
    }

    /** Called by the states that allow check-in. */
    public void markCheckedIn(Attendee attendee) {
        if (!isRegistered(attendee)) {
            throw new IllegalArgumentException(attendee.getName() + " is not registered for " + name);
        }
        checkedIn.add(attendee);
    }

    /** Builds a basic ticket and wraps it in one decorator per add-on. */
    public Ticket issueTicket(Attendee attendee, List<TicketAddOn> addOns) {
        Ticket ticket = new BasicTicket(this, attendee);
        for (TicketAddOn addOn : addOns) {
            ticket = addOn.applyTo(ticket);
        }
        return ticket;
    }

    /** Seats the attendee and confirms through the EventBus (used by the states that register people). */
    public void seat(Attendee attendee, Ticket ticket) {
        addRegistration(attendee, ticket);
        EventBus.getInstance().publish(new SystemEvent(SystemEventType.EVENT_REGISTERED,
                "You are registered for " + name + ": " + ticket, attendee, this));
    }

    /**
     * Gives free seats to the people waiting, first in line first. Only the
     * promoted person is told, not every attendee.
     */
    public void promoteFromWaitlist() {
        while (!isFull()) {
            WaitlistEntry next = pollWaitlist();
            if (next == null) {
                return;
            }
            Attendee attendee = next.attendee();
            Ticket ticket = issueTicket(attendee, next.addOns());
            addRegistration(attendee, ticket);
            String message = "a seat opened up - you are now registered (" + ticket.description() + ")";
            attendee.update(this, EventChange.WAITLIST_PROMOTED, message);
            EventBus.getInstance().publish(new SystemEvent(SystemEventType.WAITLIST_PROMOTED,
                    name + ": " + message, attendee, this));
        }
    }

    public boolean hasPeople() {
        return !registrations.isEmpty() || !waitlist.isEmpty();
    }

    /** Used when the event is deleted: nobody keeps listening to it. */
    public void removeAllObservers() {
        observers.clear();
    }

    // ---- Editing event details ----

    public void rename(String newName) {
        requireName(newName);
        requireEditable("rename it");
        this.name = newName;
    }

    /**
     * Changes how many seats the event has. It cannot drop below the number
     * already registered. Filling newly added seats from the waitlist is done
     * by {@link EventService#setCapacity}, so call that instead. (Public only
     * because EventService lives in the model package.)
     */
    public void setCapacity(int newCapacity) {
        if (newCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        requireEditable("change its capacity");
        if (newCapacity < registrations.size()) {
            throw new IllegalArgumentException("Capacity cannot be below the " + registrations.size()
                    + " people already registered for " + name);
        }
        this.capacity = newCapacity;
    }

    // ---- Getters ----

    public String getId() { return id; }
    public String getName() { return name; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getLocation() { return location; }
    public int getCapacity() { return capacity; }
    public double getBaseTicketPrice() { return baseTicketPrice; }

    /** Applies to tickets issued from now on; tickets already issued keep their price. */
    public void setBaseTicketPrice(double price) {
        requirePrice(price);
        requireEditable("change its ticket price");
        this.baseTicketPrice = price;
    }

    public boolean isCancelled() { return state instanceof CancelledState; }

    public List<Attendee> getAttendees() {
        return List.copyOf(registrations.keySet());
    }

    /** Lets Communication reach every registered attendee without knowing this class. */
    @Override
    public List<Attendee> getAudience() {
        return getAttendees();
    }

    public Ticket getTicket(Attendee attendee) {
        return registrations.get(attendee);
    }

    public Map<Attendee, Ticket> getRegistrations() {
        return Collections.unmodifiableMap(registrations);
    }

    public List<Attendee> getWaitlist() {
        return waitlist.stream().map(WaitlistEntry::attendee).toList();
    }

    public Set<Attendee> getCheckedIn() {
        return Collections.unmodifiableSet(checkedIn);
    }

    public String summary() {
        return String.format("%s [%s] %s | %s @ %s | %d/%d registered%s | %s",
                id, getType(), name, dateTime.format(DISPLAY_FORMAT), location,
                registrations.size(), capacity,
                waitlist.isEmpty() ? "" : ", " + waitlist.size() + " waitlisted",
                isCancelled() ? "CANCELLED" : details());
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
