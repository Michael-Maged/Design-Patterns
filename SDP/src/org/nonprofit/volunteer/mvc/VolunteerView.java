package org.nonprofit.volunteer.mvc;

import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

import org.nonprofit.core.observer.SystemEvent;
import org.nonprofit.core.observer.SystemObserver;
import org.nonprofit.volunteer.iterator.VolunteerIterator;
import org.nonprofit.volunteer.model.Task;
import org.nonprofit.volunteer.model.Volunteer;

/**
 * MVC pattern (view): everything the user sees in the Volunteers screen.
 * It prints menus, lists and messages and reads what the user types, but
 * makes no decisions - the {@link VolunteerController} does that.
 *
 * It is also an OBSERVER of the EventBus: when the model assigns a task, the
 * view is told and shows a notification, the same way the views in the
 * textbook's MVC chapter observe the model.
 */
public class VolunteerView implements SystemObserver {
    private final Scanner in;
    private final PrintStream out;

    public VolunteerView(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    /** Reads from the keyboard and prints to the console. */
    public VolunteerView() {
        this(new Scanner(System.in), System.out);
    }

    // ---- Menus and input ----

    /** The menu as the stand-alone screen shows it, with "0. Exit". */
    public int showMenu(String currentRule) {
        return showMenu(currentRule, "Exit");
    }

    /**
     * Shows the main Volunteers menu and returns the number chosen,
     * -1 if the input was not a number, or 0 if there is no more input.
     *
     * @param zeroLabel "Exit" for the stand-alone screen, "Back" when opened from the main menu
     */
    public int showMenu(String currentRule, String zeroLabel) {
        out.println();
        out.println("========== VOLUNTEERS ==========");
        out.println("Assignment rule: " + currentRule);
        out.println(" 1. List volunteers");
        out.println(" 2. Register a volunteer");
        out.println(" 3. Update a volunteer's profile or contact details");
        out.println(" 4. Remove a volunteer");
        out.println(" 5. Add a task");
        out.println(" 6. List tasks");
        out.println(" 7. Update a task");
        out.println(" 8. Remove a task");
        out.println(" 9. Change the assignment rule");
        out.println("10. Suggest a volunteer for a task");
        out.println("11. Assign a task");
        out.println("12. Assign all open tasks");
        out.println("13. Unassign a task");
        out.println("14. Log hours for a task");
        out.println("15. Show the leaderboard");
        out.println("16. Issue an hours certificate");
        out.println("17. Issue an event participation certificate");
        out.println("18. Browse volunteers by day, skill or hours");
        out.println(" 0. " + zeroLabel);
        return askNumber("Choose");
    }

    /** Shows the profile sub-menu and returns the number chosen. */
    public int showProfileMenu() {
        out.println(" 1. Add a skill        2. Remove a skill");
        out.println(" 3. Add a day          4. Remove a day");
        out.println(" 5. Add a preference   6. Remove a preference");
        out.println(" 7. Contact details (name, e-mail, phone, contact method)");
        return askNumber("What do you want to change");
    }

    /** Shows the assignment rules and returns the number chosen. */
    public int showRuleMenu() {
        out.println(" 1. Skill-based");
        out.println(" 2. Availability-based");
        out.println(" 3. Preference-based");
        return askNumber("Choose a rule");
    }

    /** Shows the ways to browse the volunteers and returns the number chosen. */
    public int showBrowseMenu() {
        out.println(" 1. Available on a day");
        out.println(" 2. With a skill");
        out.println(" 3. Most hours first");
        return askNumber("Browse by");
    }

    /** Asks a question and returns the answer without surrounding spaces ("" if there is no more input). */
    public String ask(String prompt) {
        out.print(prompt + ": ");
        if (!in.hasNextLine()) {
            return "";
        }
        return in.nextLine().trim();
    }

    /** Asks for a whole number; returns -1 if the answer is not a number and 0 if there is no more input. */
    public int askNumber(String prompt) {
        out.print(prompt + ": ");
        if (!in.hasNextLine()) {
            return 0;
        }
        String answer = in.nextLine().trim();
        try {
            return Integer.parseInt(answer);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ---- Output ----

    public void showVolunteers(List<Volunteer> volunteers) {
        if (volunteers.isEmpty()) {
            out.println("No volunteers yet.");
            return;
        }
        for (Volunteer v : volunteers) {
            out.println("  " + v.summary());
        }
    }

    /** Shows whoever the iterator gives out; the view does not know how they were chosen. */
    public void showVolunteers(VolunteerIterator volunteers) {
        if (!volunteers.hasNext()) {
            out.println("No volunteers match.");
            return;
        }
        while (volunteers.hasNext()) {
            out.println("  " + volunteers.next().summary());
        }
    }

    public void showTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            out.println("No tasks yet.");
            return;
        }
        for (Task t : tasks) {
            out.println("  " + t.summary());
        }
    }

    /** For multi-line text such as certificates and the leaderboard. */
    public void showText(String text) {
        out.println(text);
    }

    public void showMessage(String message) {
        out.println(">> " + message);
    }

    /** What the Communication module delivered (or skipped), one line each, already indented. */
    public void showDeliveries(List<String> lines) {
        for (String line : lines) {
            out.println(line);
        }
    }

    public void showError(String message) {
        out.println("!! " + message);
    }

    /** Called by the EventBus when the model publishes something the view subscribed to. */
    @Override
    public void onEvent(SystemEvent event) {
        String to = event.getRecipient() == null ? "everyone" : event.getRecipient().getName();
        out.println("   [Notification to " + to + "] " + event.getMessage());
    }
}
