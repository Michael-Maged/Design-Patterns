package org.nonprofit.volunteer.iterator;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (Iterator): walks volunteers one at a time. Whoever uses
 * it does not know how they are stored, or which of them it skips.
 */
public interface VolunteerIterator {

    /** @return true if {@link #next()} has another volunteer to give */
    boolean hasNext();

    /**
     * @return the next volunteer
     * @throws java.util.NoSuchElementException if there are none left
     */
    Volunteer next();
}
