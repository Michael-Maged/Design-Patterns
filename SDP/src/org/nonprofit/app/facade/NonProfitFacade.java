package org.nonprofit.app.facade;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.nonprofit.app.singleton.BroadcastGroup;
import org.nonprofit.app.singleton.DataStore;
import org.nonprofit.beneficiary.command.CommandHistory;
import org.nonprofit.beneficiary.command.HistoryEntry;
import org.nonprofit.beneficiary.model.BeneficiaryService;
import org.nonprofit.beneficiary.model.Distribution;
import org.nonprofit.communication.model.CommunicationService;
import org.nonprofit.core.model.Audience;
import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.core.model.Person;
import org.nonprofit.core.security.Role;
import org.nonprofit.core.security.Session;
import org.nonprofit.core.security.User;
import org.nonprofit.core.security.UserService;
import org.nonprofit.donation.factorymethod.Donation;
import org.nonprofit.donation.model.DonationForm;
import org.nonprofit.donation.model.DonationService;
import org.nonprofit.donation.proxy.AuditEntry;
import org.nonprofit.donation.proxy.DonationOperations;
import org.nonprofit.event.decorator.TicketAddOn;
import org.nonprofit.event.model.EventService;
import org.nonprofit.event.model.RegistrationResult;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.event.observer.Event;
import org.nonprofit.volunteer.model.Task;
import org.nonprofit.volunteer.model.Volunteer;
import org.nonprofit.volunteer.model.VolunteerService;

/**
 * FACADE pattern (Facade): the one simple entry point the console menu, the
 * JavaFX window and the demo use to work with the whole system.
 *
 * The subsystems are the five module services, the user accounts and the
 * session, all held by the {@link DataStore} Singleton. They are unchanged and
 * do not know the facade exists. The facade gives:
 * <ul>
 *   <li><b>simple calls for everyday jobs</b> ({@link #recordDonation},
 *       {@link #registerVolunteer}, {@link #createEvent}, {@link #distributeResources},
 *       {@link #broadcast}), so a screen does not need to know which service does what;</li>
 *   <li><b>jobs that need several modules at once</b>: {@link #registerAttendee}
 *       (put a new person on file and register them in one step),
 *       {@link #staffEvent} (Events + Volunteers: make a task on the event's day and let the
 *       assignment strategy pick a volunteer, who is then told through Communication) and
 *       {@link #dashboardSummary} (numbers from all five modules);</li>
 *   <li><b>login and the admin checks</b> ({@link #login}, {@link #isAdmin}, {@link #users}).</li>
 * </ul>
 *
 * The module screens still need their own service for their detailed menus;
 * they get it from here ({@link #donations()}, {@link #volunteers()} ...), so
 * the facade is the only place the user interface reaches the subsystems.
 * {@link #donations()} hands out the donation PROXY
 * ({@link org.nonprofit.donation.proxy.DonationServiceProxy}) typed as
 * {@link DonationOperations}, so removing a donor or printing a tax statement
 * needs the ADMIN or FINANCE role and every call is audited; no screen had to
 * change. The facade's own jobs ({@link #recordDonation}, {@link #dashboardSummary})
 * still use the real service.
 *
 * {@link #beneficiaryHistory()} hands out the Beneficiaries COMMAND history
 * (the Invoker): the Beneficiaries screens run every change through it, so
 * it can be undone and redone, and the admin tab reads its log
 * ({@link #beneficiaryHistoryLog()}).
 *
 * The Events admin tab reads every event with its STATE ({@link #eventsForAdmin()})
 * and forces a change with {@link #openEvent}, {@link #startEvent},
 * {@link #finishEvent} or {@link #cancelEvent}; the event's current state
 * refuses a change it does not allow.
 */
public class NonProfitFacade {
    private final DataStore store;

    public NonProfitFacade(DataStore store) {
        if (store == null) {
            throw new IllegalArgumentException("The data store is required");
        }
        this.store = store;
    }

    /** The facade over the one {@link DataStore}. */
    public static NonProfitFacade create() {
        return new NonProfitFacade(DataStore.getInstance());
    }

    public String organisation() {
        return DataStore.ORGANISATION;
    }

    // ===================== Login and users =====================

    /** @throws IllegalArgumentException if the username or password is wrong */
    public User login(String username, String password) {
        return Session.login(store.getUserService(), username, password);
    }

    public void logout() {
        Session.logout();
    }

    /** @return the signed-in user, or null */
    public User currentUser() {
        return Session.currentUser();
    }

    /** True if the signed-in user may open the admin pages. */
    public boolean isAdmin() {
        return Session.hasRole(Role.ADMIN);
    }

    /** The user accounts, for the admin pages only. */
    public UserService users() {
        Session.require(Role.ADMIN);
        return store.getUserService();
    }

    // ===================== Subsystems for the module screens =====================

    /** The donation PROXY (role check + audit log), typed as the Subject interface. */
    public DonationOperations donations() { return store.getDonationOperations(); }
    public VolunteerService volunteers() { return store.getVolunteerService(); }
    public EventService events() { return store.getEventService(); }
    public BeneficiaryService beneficiaries() { return store.getBeneficiaryService(); }
    /** COMMAND: the Invoker the Beneficiaries screens send every change through (undo / redo). */
    public CommandHistory beneficiaryHistory() { return store.getBeneficiaryHistory(); }
    public CommunicationService communication() { return store.getCommunicationService(); }

    /** Every call made through {@link #donations()}, oldest first. For the admin pages only. */
    public List<AuditEntry> donationAuditLog() {
        Session.require(Role.ADMIN);
        return store.getDonationProxy().getAuditLog();
    }

    /** Only the calls the donation proxy refused, oldest first. For the admin pages only. */
    public List<AuditEntry> deniedDonationAttempts() {
        Session.require(Role.ADMIN);
        return store.getDonationProxy().getDeniedEntries();
    }

    /** Every beneficiary change, undo and redo, with who did it, oldest first. For the admin pages only. */
    public List<HistoryEntry> beneficiaryHistoryLog() {
        Session.require(Role.ADMIN);
        return store.getBeneficiaryHistory().history();
    }

    /** Every event with its current STATE, for the Events admin tab. For the admin pages only. */
    public List<Event> eventsForAdmin() {
        Session.require(Role.ADMIN);
        return store.getEventService().listEvents();
    }

    /** Forces an event to Open (from Draft). The event's state refuses a change it does not allow. Admin only. */
    public void openEvent(String eventId) {
        Session.require(Role.ADMIN);
        store.getEventService().openEvent(eventId);
    }

    /** Forces an event to Ongoing (from Open or Full). Admin only. */
    public void startEvent(String eventId) {
        Session.require(Role.ADMIN);
        store.getEventService().startEvent(eventId);
    }

    /** Forces an event to Completed (from Ongoing). Admin only. */
    public void finishEvent(String eventId) {
        Session.require(Role.ADMIN);
        store.getEventService().finishEvent(eventId);
    }

    /** Cancels an event and tells the people registered or waiting (from Draft, Open or Full). Admin only. */
    public void cancelEvent(String eventId) {
        Session.require(Role.ADMIN);
        store.getEventService().cancelEvent(eventId);
    }

    // ===================== Everyday jobs (one module each) =====================

    /** Records a donation; the thank-you goes out through the EventBus and Communication. */
    public Donation recordDonation(String donorId, String type, LocalDate date, DonationForm form) {
        return store.getDonationService().donate(donorId, type, date, form);
    }

    public Volunteer registerVolunteer(String name, String email, String phone, ContactPreference contact,
            List<String> skills) {
        Volunteer volunteer = new Volunteer(name, email, phone, contact);
        for (String skill : skills) {
            volunteer.addSkill(skill);
        }
        return store.getVolunteerService().registerVolunteer(volunteer);
    }

    /** Lets the current assignment strategy pick a volunteer. @return who got it, or null if nobody fits */
    public Volunteer assignVolunteer(String taskId) {
        return store.getVolunteerService().assign(taskId);
    }

    /** @param type "fundraiser", "workshop" or "outreach program" (the event Simple Factory reads it) */
    public Event createEvent(String type, String name, LocalDateTime when, String location, int capacity) {
        return store.getEventService().createEvent(type, name, when, location, capacity);
    }

    /** Shares stock between the open needs of one category, using the current allocation strategy. */
    public List<Distribution> distributeResources(String program, String category, int units, LocalDate date) {
        return store.getBeneficiaryService().distribute(program, category, units, date);
    }

    /** @param group "donors", "volunteers", "attendees" or "beneficiaries". @return how many were reached */
    public int broadcast(String group, String subject, String text, boolean urgent) {
        return store.getCommunicationService().broadcast(store.membersOf(group), subject, text, urgent);
    }

    /** Sends a sample message through one channel's provider. @return true if the provider accepted it */
    public boolean testChannel(ContactPreference channel) {
        return store.getCommunicationService().testChannel(channel);
    }

    // ===================== Jobs that need several modules =====================

    /**
     * Puts a new person on file and registers them for an event in one step
     * (a person who is turned away is not kept). The confirmation goes out
     * through Communication.
     */
    public RegistrationResult registerAttendee(String eventId, String name, String email, String phone,
            ContactPreference contact, TicketAddOn... addOns) {
        return registerAttendee(eventId, name, email, phone, contact, LocalDateTime.now(), addOns);
    }

    /** As above, with "now" given (the demo uses a fixed date). */
    public RegistrationResult registerAttendee(String eventId, String name, String email, String phone,
            ContactPreference contact, LocalDateTime now, TicketAddOn... addOns) {
        EventService events = store.getEventService();
        requireEvent(eventId);
        Attendee attendee = new Attendee(name, email, phone, contact);
        // register(...) throws if the event is cancelled or has started, so the person is only kept on success.
        RegistrationResult result = events.register(eventId, attendee, now, addOns);
        events.addAttendee(attendee);
        return result;
    }

    /**
     * Events + Volunteers + Communication: makes a volunteer task for an
     * event, on the event's day, and lets the volunteer assignment strategy
     * pick someone. The chosen volunteer is told through the EventBus.
     *
     * @return the task (check {@link Task#getAssignedVolunteer()}: null if nobody was free with that skill)
     */
    public Task staffEvent(String eventId, String taskName, String requiredSkill, String category) {
        Event event = requireEvent(eventId);
        VolunteerService volunteers = store.getVolunteerService();
        Task task = volunteers.addTask(new Task(taskName, requiredSkill, event.getDateTime().getDayOfWeek(),
                category, event.getName()));
        volunteers.assign(task.getId());
        return task;
    }

    /** The admin dashboard: counts from all five modules, with upcoming events counted from now. */
    public DashboardSummary dashboardSummary() {
        return dashboardSummary(LocalDateTime.now());
    }

    public DashboardSummary dashboardSummary(LocalDateTime now) {
        DonationService donations = store.getDonationService();
        VolunteerService volunteers = store.getVolunteerService();
        EventService events = store.getEventService();
        BeneficiaryService beneficiaries = store.getBeneficiaryService();
        return new DashboardSummary(
                donations.getTotalRaised(),
                donations.getDonors().size(),
                donations.getDonations().size(),
                volunteers.listVolunteers().size(),
                volunteers.openTasks().size(),
                events.upcomingEvents(now).size(),
                events.listAttendees().size(),
                beneficiaries.listBeneficiaries().size(),
                beneficiaries.openNeeds().size(),
                store.getCommunicationService().getLog().size(),
                store.getUserService().listUsers().size());
    }

    // ===================== Look-ups for the Communication screen =====================

    public List<? extends Person> membersOf(String group) {
        return store.membersOf(group);
    }

    public List<? extends Person> membersOf(BroadcastGroup group) {
        return store.membersOf(group);
    }

    public Person findPerson(String personId) {
        return store.findPerson(personId);
    }

    public Audience eventAudience(String eventId) {
        return store.eventAudience(eventId);
    }

    /** What Communication sent since the last call (e-mails, SMS, posts), for the screens to show. */
    public List<String> takeDeliveries() {
        return store.getCommunicationService().takeOutput();
    }

    private Event requireEvent(String eventId) {
        return store.getEventService().findEvent(eventId)
                .orElseThrow(() -> new IllegalArgumentException("No event " + eventId));
    }
}
