package org.nonprofit.volunteer;

import java.time.DayOfWeek;
import java.time.LocalDate;

import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.core.observer.EventBus;
import org.nonprofit.core.observer.SystemEvent;
import org.nonprofit.core.observer.SystemEventType;
import org.nonprofit.core.observer.SystemObserver;
import org.nonprofit.volunteer.iterator.VolunteerAggregate;
import org.nonprofit.volunteer.iterator.VolunteerIterator;
import org.nonprofit.volunteer.strategy.AssignmentMode;
import org.nonprofit.volunteer.strategy.AssignmentStrategy;
import org.nonprofit.volunteer.strategy.AvailabilityBasedAssignment;
import org.nonprofit.volunteer.strategy.PreferenceBasedAssignment;
import org.nonprofit.volunteer.strategy.SkillBasedAssignment;
import org.nonprofit.volunteer.model.Task;
import org.nonprofit.volunteer.model.Volunteer;
import org.nonprofit.volunteer.model.VolunteerService;

/**
 * Stand-alone walkthrough of the Volunteers module, showing each pattern.
 * Run: java -cp bin org.nonprofit.volunteer.VolunteerDemo
 */
public class VolunteerDemo {

    public static void main(String[] args) {
        // Until the Communication module is merged, a simple subscriber
        // stands in for it and prints what it would send.
        EventBus.getInstance().subscribe(SystemEventType.VOLUNTEER_ASSIGNED, new SystemObserver() {
            @Override
            public void onEvent(SystemEvent event) {
                System.out.println("    [EventBus] " + event);
            }
        });

        VolunteerService service = new VolunteerService();
        LocalDate today = LocalDate.of(2026, 11, 1);

        heading("1. Volunteer profiles: skills, availability, preferences");
        Volunteer sara = service.registerVolunteer(
                new Volunteer("Sara Mostafa", "sara@example.org", "+20110000001", ContactPreference.EMAIL)
                        .addSkill("First Aid").addSkill("Teaching")
                        .addAvailability(DayOfWeek.MONDAY, DayOfWeek.SATURDAY)
                        .addPreference("health"));
        Volunteer karim = service.registerVolunteer(
                new Volunteer("Karim Fathy", "karim@example.org", "+20110000002")
                        .addSkill("first aid").addSkill("driving")
                        .addAvailability(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
                        .addPreference("logistics"));
        Volunteer nour = service.registerVolunteer(
                new Volunteer("Nour Adel", "nour@example.org", "+20110000003")
                        .addSkill("cooking")
                        .addAvailability(DayOfWeek.SATURDAY)
                        .addPreference("food"));

        // Some history: past tasks with hours, and work already booked this week.
        Task delivery = service.addTask(new Task("Delivery run", "driving", DayOfWeek.SUNDAY,
                "logistics", "Neighbourhood Food Drive"));
        Task reading = service.addTask(new Task("Reading class", "teaching", DayOfWeek.MONDAY, "education"));
        service.assign(delivery.getId());
        service.logHours(delivery.getId(), 6, today.minusDays(7));
        service.assign(reading.getId());
        service.logHours(reading.getId(), 3, today.minusDays(6));
        service.assign(service.addTask(new Task("Van driver", "driving", DayOfWeek.SUNDAY, "logistics")).getId());
        service.assign(service.addTask(new Task("Tutor", "teaching", DayOfWeek.MONDAY, "education")).getId());
        for (Volunteer v : service.listVolunteers()) {
            System.out.println("  " + v.summary());
        }

        heading("2. STRATEGY - the same task, three strategies, three answers");
        Task medicalTent = service.addTask(new Task("Medical tent", "first aid", DayOfWeek.SATURDAY,
                "health", "Neighbourhood Food Drive"));
        System.out.println("  " + medicalTent.summary());
        AssignmentStrategy[] strategies = {
                new SkillBasedAssignment(), new AvailabilityBasedAssignment(), new PreferenceBasedAssignment() };
        for (AssignmentStrategy strategy : strategies) {
            service.setStrategy(strategy);
            System.out.printf("  %-52s -> %s%n", strategy.name(), name(service.suggest(medicalTent.getId())));
        }

        heading("3. Strategy chosen at runtime from user input (\"preference\")");
        service.setStrategy(AssignmentMode.fromString("preference"));
        System.out.println("  Assigned: " + name(service.assign(medicalTent.getId())));

        heading("4. Filling the rest of Saturday with the skill-based strategy");
        service.setStrategy(AssignmentMode.SKILL);
        service.addTask(new Task("Kitchen helper", "cooking", DayOfWeek.SATURDAY, "food", "Neighbourhood Food Drive"));
        service.addTask(new Task("Medic backup", "first aid", DayOfWeek.SATURDAY, "health", "Neighbourhood Food Drive"));
        Task extraMedic = service.addTask(new Task("Second medic", "first aid", DayOfWeek.SATURDAY, "health"));
        System.out.println("  Filled " + service.assignAllOpen() + " task(s); nobody is free for "
                + extraMedic + " (one task per day each)");
        for (Task t : service.listTasks()) {
            System.out.println("  " + t.summary());
        }

        heading("5. Logging hours and the leaderboard");
        for (Task task : service.listTasks()) {
            if (task.isAssigned() && !task.isCompleted() && task.getDay() == DayOfWeek.SATURDAY) {
                service.logHours(task.getId(), task.getName().startsWith("Medic") ? 5 : 4, today.plusDays(6));
            }
        }
        System.out.println(service.leaderboardReport(3));

        heading("6. TEMPLATE METHOD - two certificates, one layout");
        System.out.println(service.issueHoursCertificate(karim.getId(), today.plusDays(7)));
        System.out.println(service.issueParticipationCertificate(sara.getId(),
                "Neighbourhood Food Drive", today.plusDays(7)));
        Volunteer newcomer = service.registerVolunteer(new Volunteer("Hana Ibrahim", "hana@example.org", "+20110000004"));
        try {
            service.issueHoursCertificate(newcomer.getId(), today.plusDays(7));
        } catch (IllegalStateException e) {
            System.out.println("  Rejected: " + e.getMessage());
        }

        heading("7. ITERATOR - one collection, walked in different ways");
        VolunteerAggregate volunteers = service.getVolunteers();
        walk("Everyone", volunteers.createIterator());
        walk("Available on Monday", volunteers.createAvailableOnIterator(DayOfWeek.MONDAY));
        walk("No open task on Monday", volunteers.createUnbookedOnIterator(DayOfWeek.MONDAY));
        walk("With first aid", volunteers.createSkillIterator("First Aid"));
        walk("Most hours first", volunteers.createTopHoursIterator());

        heading("8. Removing a volunteer frees their open tasks");
        service.removeVolunteer(nour.getId());
        service.removeVolunteer(karim.getId());
        for (Task t : service.openTasks()) {
            System.out.println("  back in the pool: " + t.summary());
        }
    }

    /** The client: the same loop works for every iterator. */
    private static void walk(String label, VolunteerIterator iterator) {
        StringBuilder names = new StringBuilder();
        while (iterator.hasNext()) {
            names.append(names.length() == 0 ? "" : ", ").append(iterator.next().getName());
        }
        System.out.printf("  %-24s -> %s%n", label, names);
    }

    private static String name(Volunteer volunteer) {
        return volunteer == null ? "nobody fits" : volunteer.getName();
    }

    private static void heading(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }
}
