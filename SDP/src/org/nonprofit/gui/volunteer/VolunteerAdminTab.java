package org.nonprofit.gui.volunteer;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import org.nonprofit.gui.admin.AdminTab;
import org.nonprofit.gui.common.Dialogs;
import org.nonprofit.gui.common.Ui;
import org.nonprofit.volunteer.iterator.VolunteerAggregate;
import org.nonprofit.volunteer.iterator.VolunteerIterator;
import org.nonprofit.volunteer.model.VolunteerService;

import javafx.scene.Node;

/**
 * MVC pattern (controller) for the Volunteers admin tab.
 *
 * ITERATOR pattern in the GUI (the Client): each button asks the
 * {@link VolunteerAggregate} for a different iterator and the same table is
 * filled from it. The tab never sees how the volunteers are stored.
 */
public class VolunteerAdminTab implements AdminTab {
    private final VolunteerAggregate volunteers;
    private final Dialogs dialogs;
    private final VolunteerAdminPanel panel = new VolunteerAdminPanel();
    /** The last way of browsing, repeated when the tab is opened again so its rows are up to date. */
    private Runnable current = this::browseEveryone;

    public VolunteerAdminTab(VolunteerService service, Dialogs dialogs) {
        this.volunteers = service.getVolunteers();
        this.dialogs = dialogs;
        panel.onByDay(() -> {
            DayOfWeek day = panel.selectedDay();
            browse(() -> show(volunteers.createAvailableOnIterator(day), "available on " + Ui.display(day)));
        });
        panel.onBySkill(() -> {
            String skill = panel.selectedSkill();
            browse(() -> show(volunteers.createSkillIterator(skill), "with the skill " + skill));
        });
        panel.onByHours(() -> browse(() -> show(volunteers.createTopHoursIterator(), "ranked by hours, most first")));
        panel.onEveryone(() -> browse(this::browseEveryone));
    }

    @Override
    public String title() {
        return "Volunteers";
    }

    @Override
    public Node content() {
        return panel.getRoot();
    }

    @Override
    public void refresh() {
        panel.showSkills(knownSkills());
        current.run();
    }

    /** Shows the volunteers this way now and, if that worked, again on every refresh. */
    private void browse(Runnable way) {
        try {
            way.run();
            current = way;
        } catch (IllegalArgumentException e) {
            dialogs.error(e.getMessage());
        }
    }

    private void browseEveryone() {
        show(volunteers.createIterator(), "in the order they registered");
    }

    private void show(VolunteerIterator iterator, String description) {
        int count = panel.showVolunteers(iterator);
        panel.showStatus(count + " volunteer(s) " + description + ".");
    }

    /** Every skill at least one volunteer has, in alphabetical order. */
    private List<String> knownSkills() {
        TreeSet<String> skills = new TreeSet<>();
        VolunteerIterator iterator = volunteers.createIterator();
        while (iterator.hasNext()) {
            skills.addAll(iterator.next().getSkills());
        }
        return new ArrayList<>(skills);
    }
}
