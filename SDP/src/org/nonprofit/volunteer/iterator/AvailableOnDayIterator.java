package org.nonprofit.volunteer.iterator;

import java.time.DayOfWeek;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (ConcreteIterator): only volunteers whose profile says
 * they can work on the given day. They may already have a task that day;
 * see {@link UnbookedOnDayIterator} for that.
 */
public class AvailableOnDayIterator extends FilteringIterator {
    private final DayOfWeek day;

    AvailableOnDayIterator(VolunteerIterator source, DayOfWeek day) {
        super(source);
        if (day == null) {
            throw new IllegalArgumentException("Day is required");
        }
        this.day = day;
    }

    @Override
    protected boolean accepts(Volunteer volunteer) {
        return volunteer.isAvailableOn(day);
    }
}
