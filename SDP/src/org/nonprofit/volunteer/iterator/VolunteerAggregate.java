package org.nonprofit.volunteer.iterator;

import java.time.DayOfWeek;

/**
 * ITERATOR pattern (Aggregate): a group of volunteers that can be walked.
 * It only hands out iterators, never the collection behind them.
 */
public interface VolunteerAggregate {

    /** Every volunteer, in the order they registered. */
    VolunteerIterator createIterator();

    /** Only the volunteers who can work on that day. */
    VolunteerIterator createAvailableOnIterator(DayOfWeek day);

    /** Only the volunteers without an unfinished task on that day. */
    VolunteerIterator createUnbookedOnIterator(DayOfWeek day);

    /** Only the volunteers with that skill. */
    VolunteerIterator createSkillIterator(String skill);

    /** Every volunteer, most logged hours first. */
    VolunteerIterator createTopHoursIterator();
}
