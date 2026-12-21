package org.nonprofit.event;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.core.observer.EventBus;
import org.nonprofit.core.observer.SystemEventType;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;
import org.nonprofit.event.decorator.BasicTicket;
import org.nonprofit.event.model.EventService;
import org.nonprofit.event.simplefactory.EventType;
import org.nonprofit.event.simplefactory.Fundraiser;
import org.nonprofit.event.decorator.MealTicket;
import org.nonprofit.event.simplefactory.OutreachProgram;
import org.nonprofit.event.decorator.ParkingTicket;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.decorator.Ticket;
import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.simplefactory.Workshop;

/**
 * Stand-alone walkthrough of the Events module, showing each pattern.
 * Run: java -cp bin org.nonprofit.event.EventDemo
 */
public class EventDemo {

    public static void main(String[] args) {
        // Until the Communication module is merged, a simple subscriber
        // stands in for it and prints what it would send.
        EventBus bus = EventBus.getInstance();
        for (SystemEventType type : SystemEventType.values()) {
            bus.subscribe(type, e -> System.out.println("    [EventBus] " + e));
        }

        EventService service = new EventService();
        LocalDateTime now = LocalDateTime.of(2026, 11, 1, 9, 0);

        heading("1. FACTORY - creating events by type and from user input");
        Fundraiser gala = (Fundraiser) service.createEvent(EventType.FUNDRAISER,
                "Winter Charity Gala", now.plusDays(10).withHour(19), "Grand Hall", 100);
        gala.setFundraisingGoal(20_000);
        Workshop firstAid = (Workshop) service.createEvent("workshop",
                "First Aid Basics", now.plusHours(8), "Room 4B", 2);
        firstAid.setTopic("CPR & first aid");
        firstAid.setInstructor("Dr. Salma Adel");
        OutreachProgram foodDrive = (OutreachProgram) service.createEvent("outreach program",
                "Neighbourhood Food Drive", now.plusDays(3), "Community Center", 50);
        foodDrive.setTargetCommunity("Families in Ard El Lewa");
        service.listEvents().forEach(e -> System.out.println("  " + e.summary()));

        Attendee mona = new Attendee("Mona Hassan", "mona@example.org", "+20100000001", ContactPreference.EMAIL);
        Attendee omar = new Attendee("Omar Khaled", "omar@example.org", "+20100000002", ContactPreference.SMS);
        Attendee laila = new Attendee("Laila Samir", "laila@example.org", "+20100000003", ContactPreference.EMAIL);
        Attendee youssef = new Attendee("Youssef Ali", "youssef@example.org", "+20100000004", ContactPreference.SMS);
        List<Attendee> people = List.of(mona, omar, laila, youssef);

        heading("2. DECORATOR - tickets with stacked add-ons");
        print(service.register(gala.getId(), mona));
        print(service.register(gala.getId(), omar, TicketAddOn.VIP));
        print(service.register(gala.getId(), laila, TicketAddOn.VIP, TicketAddOn.MEAL, TicketAddOn.PARKING));
        Ticket manual = new ParkingTicket(new MealTicket(new BasicTicket(gala, youssef)));
        System.out.println("  Built by hand: " + manual);

        heading("3. Capacity and waitlist (workshop holds 2)");
        print(service.register(firstAid.getId(), mona, TicketAddOn.MEAL));
        print(service.register(firstAid.getId(), omar));
        print(service.register(firstAid.getId(), laila, TicketAddOn.PARKING));
        print(service.register(firstAid.getId(), youssef));
        print(service.register(firstAid.getId(), laila));
        System.out.println("  Omar cancels -> first person waiting is promoted:");
        service.cancelRegistration(firstAid.getId(), omar);
        showNewNotes(people);
        System.out.println("  " + firstAid.summary());

        heading("4. OBSERVER - attendees and the EventBus hear about changes");
        service.reschedule(gala.getId(), gala.getDateTime().plusDays(1));
        showNewNotes(people);
        service.relocate(gala.getId(), "Nile View Ballroom");
        showNewNotes(people);

        heading("5. Reminders for events in the next 24 hours");
        var reminded = service.sendUpcomingReminders(now, Duration.ofHours(24));
        showNewNotes(people);
        System.out.println("  Reminded: " + reminded);

        heading("6. Attendance tracking");
        service.checkIn(gala.getId(), mona);
        service.checkIn(gala.getId(), laila);
        gala.recordPledge(7_500);
        gala.recordPledge(2_500);
        System.out.println(service.attendanceReport(gala.getId()));
        System.out.println(service.attendanceReport(firstAid.getId()));

        heading("7. Cancelling an event notifies everyone registered");
        service.register(foodDrive.getId(), youssef);
        service.cancelEvent(foodDrive.getId());
        showNewNotes(people);
        try {
            service.register(foodDrive.getId(), mona);
        } catch (IllegalStateException e) {
            System.out.println("  Rejected: " + e.getMessage());
        }

        heading("8. SINGLETON - one EventBus for the whole system");
        System.out.println("  Same instance? " + (EventBus.getInstance() == bus));

        heading("9. STATE - Draft, Open, Full, Ongoing, Completed (and what each one refuses)");
        Workshop openDay = (Workshop) service.createDraft(EventType.WORKSHOP,
                "Spring Open Day", now.plusDays(2), "Room 7", 2);
        Attendee nour = new Attendee("Nour Fathy", "nour@example.org", "+20100000005", ContactPreference.EMAIL);
        Attendee hany = new Attendee("Hany Said", "hany@example.org", "+20100000006", ContactPreference.SMS);
        System.out.println("  Created as a draft: " + stateLine(openDay));
        attempt("a draft refuses registration", () -> service.register(openDay.getId(), nour));
        service.openEvent(openDay.getId());
        System.out.println("  open()   -> " + stateLine(openDay));
        service.register(openDay.getId(), nour);
        service.register(openDay.getId(), hany);
        System.out.println("  Both seats taken -> " + stateLine(openDay));
        System.out.println("  Another person now goes on the waitlist: "
                + service.register(openDay.getId(), mona).status());
        service.cancelRegistration(openDay.getId(), mona);
        service.cancelRegistration(openDay.getId(), hany);
        System.out.println("  Hany cancels -> " + stateLine(openDay));
        service.register(openDay.getId(), hany);
        service.startEvent(openDay.getId());
        System.out.println("  start()  -> " + stateLine(openDay));
        attempt("an ongoing event refuses registration", () -> service.register(openDay.getId(), mona));
        attempt("an ongoing event refuses reminders", () -> service.sendReminder(openDay.getId()));
        service.checkIn(openDay.getId(), nour);
        System.out.println("  Check-in works while ongoing: " + openDay.getCheckedIn().size() + " checked in");
        service.finishEvent(openDay.getId());
        System.out.println("  finish() -> " + stateLine(openDay));
        attempt("a completed event cannot be cancelled", () -> service.cancelEvent(openDay.getId()));
        attempt("a completed event cannot be edited", () -> service.renameEvent(openDay.getId(), "Renamed"));
        System.out.println(service.attendanceReport(openDay.getId()));

        heading("Mona's inbox");
        mona.getInbox().forEach(n -> System.out.println("  - " + n));
    }

    /** Attendees only store their notes; the demo (the view here) prints the new ones. */
    private static void showNewNotes(List<Attendee> people) {
        for (Attendee person : people) {
            for (String note : person.takeNewNotes()) {
                System.out.println("    [inbox of " + person.getName() + "] " + note);
            }
        }
    }

    private static String stateLine(Event event) {
        return event.getName() + " is " + event.getState().name().toUpperCase() + " ("
                + event.getAttendees().size() + "/" + event.getCapacity() + " registered)";
    }

    /** Shows what the current state says when an action is not allowed. */
    private static void attempt(String what, Runnable action) {
        try {
            action.run();
            System.out.println("  Allowed (" + what + "?)");
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.out.println("  Refused (" + what + "): " + e.getMessage());
        }
    }

    private static void print(RegistrationResult result) {
        switch (result.status()) {
            case REGISTERED -> System.out.println("  REGISTERED  " + result.ticket().getHolder().getName()
                    + ": " + result.ticket());
            case WAITLISTED -> System.out.println("  WAITLISTED  position " + result.waitlistPosition());
            default -> System.out.println("  " + result.status());
        }
    }

    private static void heading(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
