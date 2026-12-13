package org.nonprofit.gui.volunteer;

import java.time.DayOfWeek;
import java.util.List;

import org.nonprofit.gui.common.Ui;
import org.nonprofit.volunteer.iterator.VolunteerIterator;
import org.nonprofit.volunteer.model.Volunteer;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * MVC pattern (view): the Volunteers admin tab. A day picker, a skill picker
 * and buttons that choose how to browse, then the matching volunteers. It
 * never calls a service; {@link VolunteerAdminTab} (the controller) tells it
 * what to show.
 */
public class VolunteerAdminPanel {
    private final ComboBox<DayOfWeek> day = new ComboBox<>();
    private final Button byDay = Ui.button("Available that day", "volunteer-admin-by-day");
    private final ComboBox<String> skill = new ComboBox<>();
    private final Button bySkill = Ui.button("With that skill", "volunteer-admin-by-skill");
    private final Button byHours = Ui.button("Top hours", "volunteer-admin-by-hours");
    private final Button everyone = Ui.button("Everyone", "volunteer-admin-everyone");
    private final TableView<Volunteer> volunteers = Ui.table("volunteer-admin-table", "No volunteers match");
    private final VBox root;
    private final Label status = Ui.statusBar("volunteer-admin-status");

    public VolunteerAdminPanel() {
        day.setId("volunteer-admin-day");
        day.getItems().setAll(DayOfWeek.values());
        day.getSelectionModel().selectFirst();
        day.setConverter(new StringConverter<>() {
            @Override
            public String toString(DayOfWeek value) {
                return Ui.display(value);
            }

            @Override
            public DayOfWeek fromString(String text) {
                return null;
            }
        });
        skill.setId("volunteer-admin-skill");
        skill.setPromptText("Skill");

        volunteers.getColumns().add(Ui.column("ID", 60, Volunteer::getId));
        volunteers.getColumns().add(Ui.column("Name", 150, Volunteer::getName));
        volunteers.getColumns().add(Ui.column("Skills", 200, Volunteer::getSkills));
        volunteers.getColumns().add(Ui.column("Days", 140, v -> Ui.days(v.getAvailability())));
        volunteers.getColumns().add(Ui.column("Hours", 60, Volunteer::getTotalHours));
        volunteers.getColumns().add(Ui.column("Open tasks", 80, Volunteer::openTaskCount));

        Node browse = Ui.section("Browse volunteers",
                Ui.toolbar(day, byDay, Ui.gap(), skill, bySkill, Ui.gap(), byHours, everyone), volunteers);
        VBox.setVgrow(browse, Priority.ALWAYS);
        root = new VBox(10, browse, status);
        root.setStyle("-fx-padding: 12 0 0 0;");
    }

    // ---- What the user does ----

    public void onByDay(Runnable action) { byDay.setOnAction(e -> action.run()); }
    public void onBySkill(Runnable action) { bySkill.setOnAction(e -> action.run()); }
    public void onByHours(Runnable action) { byHours.setOnAction(e -> action.run()); }
    public void onEveryone(Runnable action) { everyone.setOnAction(e -> action.run()); }

    public DayOfWeek selectedDay() {
        return day.getValue();
    }

    /** @return the skill picked, or null */
    public String selectedSkill() {
        return skill.getValue();
    }

    // ---- What the controller shows ----

    /** Replaces the skills to pick from and keeps the one picked if it is still there. */
    public void showSkills(List<String> skills) {
        String picked = skill.getValue();
        skill.getItems().setAll(skills);
        if (skills.contains(picked)) {
            skill.setValue(picked);
        } else {
            skill.getSelectionModel().selectFirst();
        }
    }

    /**
     * Fills the table with whoever the iterator gives out.
     *
     * @return how many there were
     */
    public int showVolunteers(VolunteerIterator iterator) {
        volunteers.getItems().clear();
        while (iterator.hasNext()) {
            volunteers.getItems().add(iterator.next());
        }
        return volunteers.getItems().size();
    }

    public void showStatus(String text) {
        status.setText(text);
    }

    public Node getRoot() {
        return root;
    }
}
