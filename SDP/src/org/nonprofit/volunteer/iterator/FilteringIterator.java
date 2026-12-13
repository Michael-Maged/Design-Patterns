package org.nonprofit.volunteer.iterator;

import java.util.NoSuchElementException;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (base of the filtering ConcreteIterators): walks another
 * iterator and gives out only the volunteers a subclass {@link #accepts}.
 * It looks one volunteer ahead, because it can only answer
 * {@link #hasNext()} once it has found the next match.
 */
abstract class FilteringIterator implements VolunteerIterator {
    private final VolunteerIterator source;
    /** The next match, or null if it has not been looked for yet (or there is none). */
    private Volunteer upcoming;

    protected FilteringIterator(VolunteerIterator source) {
        this.source = source;
    }

    /** @return true if this iterator should give out the volunteer */
    protected abstract boolean accepts(Volunteer volunteer);

    @Override
    public boolean hasNext() {
        while (upcoming == null && source.hasNext()) {
            Volunteer candidate = source.next();
            if (accepts(candidate)) {
                upcoming = candidate;
            }
        }
        return upcoming != null;
    }

    @Override
    public Volunteer next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more volunteers");
        }
        Volunteer result = upcoming;
        upcoming = null;
        return result;
    }
}
