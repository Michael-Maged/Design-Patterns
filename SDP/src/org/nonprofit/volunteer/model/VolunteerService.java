package org.nonprofit.volunteer.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.core.observer.EventBus;
import org.nonprofit.core.observer.SystemEvent;
import org.nonprofit.core.observer.SystemEventType;
import org.nonprofit.volunteer.iterator.VolunteerAggregate;
import org.nonprofit.volunteer.iterator.VolunteerCollection;
import org.nonprofit.volunteer.iterator.VolunteerIterator;
import org.nonprofit.volunteer.strategy.AssignmentMode;
import org.nonprofit.volunteer.strategy.AssignmentStrategy;
import org.nonprofit.volunteer.templatemethod.Certificate;
import org.nonprofit.volunteer.templatemethod.EventParticipationCertificate;
import org.nonprofit.volunteer.templatemethod.HoursCertificate;
import org.nonprofit.volunteer.strategy.SkillBasedAssignment;
import org.nonprofit.volunteer.mvc.VolunteerController;

/**
 * Entry point of the Volunteers module (the Volunteers screen, {@link VolunteerController}, calls this).
 * Keeps volunteers and tasks, assigns tasks using the current
 * {@link AssignmentStrategy}, logs hours, ranks volunteers and issues
 * {@link Certificate}s.
 *
 * The volunteers are kept in a {@link VolunteerCollection} and walked with
 * its iterators (ITERATOR pattern), so this class does not depend on how
 * they are stored.
 */
public class VolunteerService {
    private final VolunteerCollection volunteers = new VolunteerCollection();
    private final Map<String, Task> tasks = new LinkedHashMap<>();
    private final EventBus bus = EventBus.getInstance();
    private AssignmentStrategy strategy = new SkillBasedAssignment();

    // ---- Volunteers ----

    public Volunteer registerVolunteer(Volunteer volunteer) {
        volunteers.add(volunteer);
        return volunteer;
    }

    /** @return the volunteer, or null if there is none with that id */
    public Volunteer findVolunteer(String volunteerId) {
        return volunteers.find(volunteerId);
    }

    public List<Volunteer> listVolunteers() {
        List<Volunteer> all = new ArrayList<>();
        VolunteerIterator iterator = volunteers.createIterator();
        while (iterator.hasNext()) {
            all.add(iterator.next());
        }
        return all;
    }

    /** For walking the volunteers in different ways (by day, by skill, by hours); it cannot change them. */
    public VolunteerAggregate getVolunteers() {
        return volunteers;
    }

    /** Removes a volunteer; their unfinished tasks go back to the pool. */
    public boolean removeVolunteer(String volunteerId) {
        Volunteer volunteer = volunteers.remove(volunteerId);
        if (volunteer == null) {
            return false;
        }
        for (Task task : volunteer.getTasks()) {
            if (!task.isCompleted()) {
                unassign(task.getId());
            }
        }
        return true;
    }

    /** Changes a volunteer's contact details; a blank name is refused and changes nothing. */
    public Volunteer updateVolunteerContact(String volunteerId, String name, String email, String phone,
                                            ContactPreference preferredContact) {
        Volunteer volunteer = requireVolunteer(volunteerId);
        volunteer.updateContact(name, email, phone, preferredContact);
        return volunteer;
    }

    // ---- Profile changes ----
    // Removals go through these methods, not straight to the Volunteer, so a
    // volunteer cannot lose a day or skill an unfinished task depends on.
    // Every assignment rule needs the volunteer to be available on the task's
    // day, and the task states the skill it needs (the skill-based rule, the
    // default, requires it). Preferences only steer who gets picked, so
    // removing one never affects a task that is already assigned.

    public Volunteer addSkill(String volunteerId, String skill) {
        return requireVolunteer(volunteerId).addSkill(skill);
    }

    /** Refused while the volunteer has an unfinished task that needs this skill. */
    public Volunteer removeSkill(String volunteerId, String skill) {
        Volunteer volunteer = requireVolunteer(volunteerId);
        String wanted = Volunteer.normalizeSkill(skill);
        for (Task task : volunteer.getTasks()) {
            if (!task.isCompleted() && task.getRequiredSkill().equals(wanted)) {
                throw new IllegalStateException(volunteer.getName() + " is assigned to " + task.getName()
                        + ", which needs " + wanted + "; unassign or finish that task first");
            }
        }
        return volunteer.removeSkill(skill);
    }

    public Volunteer addAvailability(String volunteerId, DayOfWeek day) {
        Volunteer volunteer = requireVolunteer(volunteerId);
        return volunteer.addAvailability(day);
    }

    /** Refused while the volunteer has an unfinished task on that day. */
    public Volunteer removeAvailability(String volunteerId, DayOfWeek day) {
        Volunteer volunteer = requireVolunteer(volunteerId);
        if (day == null) {
            throw new IllegalArgumentException("Day is required");
        }
        for (Task task : volunteer.getTasks()) {
            if (!task.isCompleted() && task.getDay() == day) {
                throw new IllegalStateException(volunteer.getName() + " is assigned to " + task.getName()
                        + " on " + day + "; unassign or finish that task first");
            }
        }
        return volunteer.removeAvailability(day);
    }

    public Volunteer addPreference(String volunteerId, String category) {
        return requireVolunteer(volunteerId).addPreference(category);
    }

    public Volunteer removePreference(String volunteerId, String category) {
        return requireVolunteer(volunteerId).removePreference(category);
    }

    // ---- Tasks ----

    public Task addTask(Task task) {
        tasks.put(task.getId(), task);
        return task;
    }

    /** @return the task, or null if there is none with that id */
    public Task findTask(String taskId) {
        return tasks.get(taskId);
    }

    public List<Task> listTasks() {
        return new ArrayList<>(tasks.values());
    }

    /**
     * Deletes a task that has not been done yet; its volunteer is freed.
     * Completed tasks stay, because logged hours and certificates refer to them.
     */
    public void removeTask(String taskId) {
        Task task = requireTask(taskId);
        if (task.isCompleted()) {
            throw new IllegalStateException(task.getName() + " is completed and its hours are on record, so it cannot be removed");
        }
        unassign(taskId);
        tasks.remove(taskId);
    }

    /**
     * Changes a task that has not been done yet. If it is assigned, the
     * change is refused when its volunteer would no longer fit: a new day
     * they are not available on or already busy on, or a new skill they do
     * not have. Everything is checked before anything changes.
     */
    public Task updateTask(String taskId, String name, String requiredSkill, DayOfWeek day,
                           String category, String eventName) {
        Task task = requireTask(taskId);
        if (task.isCompleted()) {
            throw new IllegalStateException(task.getName() + " is completed and its hours are on record, so it cannot be changed");
        }
        Task.check(name, requiredSkill, day, category);
        Volunteer volunteer = task.getAssignedVolunteer();
        if (volunteer != null) {
            if (day != task.getDay()) {
                if (!volunteer.isAvailableOn(day)) {
                    throw new IllegalStateException(volunteer.getName() + " is not available on " + day
                            + "; unassign " + task.getName() + " first");
                }
                if (volunteer.isBookedOn(day)) {
                    throw new IllegalStateException(volunteer.getName() + " already has a task on " + day
                            + "; unassign " + task.getName() + " first");
                }
            }
            String skill = Volunteer.normalizeSkill(requiredSkill);
            if (!skill.equals(task.getRequiredSkill()) && !volunteer.hasSkill(skill)) {
                throw new IllegalStateException(volunteer.getName() + " does not have the skill " + skill
                        + "; unassign " + task.getName() + " first");
            }
        }
        task.update(name, requiredSkill, day, category, eventName);
        return task;
    }

    public List<Task> openTasks() {
        List<Task> open = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (!task.isAssigned()) {
                open.add(task);
            }
        }
        return open;
    }

    // ---- Strategy ----

    public void setStrategy(AssignmentStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategy is required");
        }
        this.strategy = strategy;
    }

    public void setStrategy(AssignmentMode mode) {
        setStrategy(mode.create());
    }

    public AssignmentStrategy getStrategy() {
        return strategy;
    }

    // ---- Assignment ----

    /** Who the current strategy would choose (null if nobody fits), without assigning anyone. */
    public Volunteer suggest(String taskId) {
        Task task = requireTask(taskId);
        return strategy.pick(task, freeOn(task));
    }

    /**
     * Assigns the task to the volunteer the current strategy picks and
     * publishes VOLUNTEER_ASSIGNED on the EventBus.
     *
     * @return the assigned volunteer, or null if nobody fits
     */
    public Volunteer assign(String taskId) {
        Task task = requireTask(taskId);
        if (task.isAssigned()) {
            throw new IllegalStateException(task.getName() + " is already assigned to "
                    + task.getAssignedVolunteer().getName());
        }
        Volunteer chosen = strategy.pick(task, freeOn(task));
        if (chosen != null) {
            task.setAssignedVolunteer(chosen);
            chosen.assign(task);
            bus.publish(new SystemEvent(SystemEventType.VOLUNTEER_ASSIGNED,
                    "You are assigned to " + task.getName() + " on " + task.getDay(), chosen, task));
        }
        return chosen;
    }

    /** Assigns every open task in order; returns how many were filled. */
    public int assignAllOpen() {
        int filled = 0;
        for (Task task : openTasks()) {
            if (assign(task.getId()) != null) {
                filled++;
            }
        }
        return filled;
    }

    public void unassign(String taskId) {
        Task task = requireTask(taskId);
        if (task.isCompleted()) {
            throw new IllegalStateException(task.getName() + " is already completed");
        }
        Volunteer volunteer = task.getAssignedVolunteer();
        if (volunteer != null) {
            volunteer.unassign(task);
            task.setAssignedVolunteer(null);
        }
    }

    /** One task per day: anyone with an unfinished task that day is not a candidate. */
    private List<Volunteer> freeOn(Task task) {
        List<Volunteer> free = new ArrayList<>();
        VolunteerIterator unbooked = volunteers.createUnbookedOnIterator(task.getDay());
        while (unbooked.hasNext()) {
            free.add(unbooked.next());
        }
        return free;
    }

    // ---- Hours ----

    /** Records the hours the assigned volunteer worked and marks the task completed. */
    public void logHours(String taskId, double hours, LocalDate date) {
        Task task = requireTask(taskId);
        if (!task.isAssigned()) {
            throw new IllegalStateException(task.getName() + " has no volunteer");
        }
        if (task.isCompleted()) {
            throw new IllegalStateException("Hours for " + task.getName() + " were already logged");
        }
        // NaN ("not a number") and Infinity would slip past "hours <= 0", so they are checked too.
        if (!Double.isFinite(hours) || hours <= 0) {
            throw new IllegalArgumentException("Hours must be a positive number");
        }
        if (date == null) {
            throw new IllegalArgumentException("Date is required");
        }
        task.getAssignedVolunteer().recordHours(new HourEntry(task, hours, date));
        task.markCompleted();
    }

    /** Volunteers ranked by total hours, most first (equal hours keep their registration order). */
    public List<Volunteer> leaderboard(int top) {
        if (top < 0) {
            throw new IllegalArgumentException("Leaderboard size cannot be negative");
        }
        List<Volunteer> ranked = new ArrayList<>();
        VolunteerIterator byHours = volunteers.createTopHoursIterator();
        while (ranked.size() < top && byHours.hasNext()) {
            ranked.add(byHours.next());
        }
        return ranked;
    }

    public String leaderboardReport(int top) {
        StringBuilder sb = new StringBuilder("Volunteer leaderboard\n");
        int rank = 1;
        for (Volunteer v : leaderboard(top)) {
            sb.append(String.format("  %d. %-14s %6.1f h%n", rank++, v.getName(), v.getTotalHours()));
        }
        return sb.toString().stripTrailing();
    }

    // ---- Certificates (Template Method) ----

    public String issueHoursCertificate(String volunteerId, LocalDate date) {
        return new HoursCertificate(requireVolunteer(volunteerId), date).issue();
    }

    public String issueParticipationCertificate(String volunteerId, String eventName, LocalDate date) {
        return new EventParticipationCertificate(requireVolunteer(volunteerId), eventName, date).issue();
    }

    private Volunteer requireVolunteer(String volunteerId) {
        Volunteer volunteer = volunteers.find(volunteerId);
        if (volunteer == null) {
            throw new IllegalArgumentException("No volunteer with id " + volunteerId);
        }
        return volunteer;
    }

    private Task requireTask(String taskId) {
        Task task = tasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("No task with id " + taskId);
        }
        return task;
    }
}
