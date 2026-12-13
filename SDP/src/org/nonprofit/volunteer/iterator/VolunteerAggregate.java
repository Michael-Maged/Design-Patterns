package org.nonprofit.volunteer.iterator;

/**
 * ITERATOR pattern (Aggregate): a group of volunteers that can be walked.
 * It only hands out iterators, never the collection behind them.
 */
public interface VolunteerAggregate {

    /** Every volunteer, in the order they registered. */
    VolunteerIterator createIterator();
}
