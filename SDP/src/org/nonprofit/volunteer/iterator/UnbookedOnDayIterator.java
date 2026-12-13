package org.nonprofit.volunteer.iterator;

import java.time.DayOfWeek;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (ConcreteIterator): only volunteers without an unfinished
 * task on the given day. This is the "one task per day" rule; whether they
 * work that day at all is {@link AvailableOnDayIterator}'s question.
 */
public class UnbookedOnDayIterator extends FilteringIterator {
    private final DayOfWeek day;

    UnbookedOnDayIterator(VolunteerIterator source, DayOfWeek day) {
        super(source);
        if (day == null) {
            throw new IllegalArgumentException("Day is required");
        }
        this.day = day;
    }

    @Override
    protected boolean accepts(Volunteer volunteer) {
        return !volunteer.isBookedOn(day);
    }
}
