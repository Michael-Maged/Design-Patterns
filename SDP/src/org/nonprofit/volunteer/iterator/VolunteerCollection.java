package org.nonprofit.volunteer.iterator;

import java.time.DayOfWeek;
import java.util.LinkedHashMap;
import java.util.Map;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (ConcreteAggregate): stores the volunteers by id. The map
 * stays private: other classes look a volunteer up by id or walk them with
 * an iterator, so the storage could change without touching them.
 */
public class VolunteerCollection implements VolunteerAggregate {
    private final Map<String, Volunteer> volunteers = new LinkedHashMap<>();

    public void add(Volunteer volunteer) {
        volunteers.put(volunteer.getId(), volunteer);
    }

    /** @return the volunteer, or null if there is none with that id */
    public Volunteer find(String volunteerId) {
        return volunteers.get(volunteerId);
    }

    /** @return the volunteer that was removed, or null if there is none with that id */
    public Volunteer remove(String volunteerId) {
        return volunteers.remove(volunteerId);
    }

    @Override
    public VolunteerIterator createIterator() {
        return new AllVolunteersIterator(volunteers.values());
    }

    @Override
    public VolunteerIterator createAvailableOnIterator(DayOfWeek day) {
        return new AvailableOnDayIterator(createIterator(), day);
    }

    @Override
    public VolunteerIterator createUnbookedOnIterator(DayOfWeek day) {
        return new UnbookedOnDayIterator(createIterator(), day);
    }

    @Override
    public VolunteerIterator createSkillIterator(String skill) {
        return new SkillIterator(createIterator(), skill);
    }

    @Override
    public VolunteerIterator createTopHoursIterator() {
        return new TopHoursIterator(createIterator());
    }
}
