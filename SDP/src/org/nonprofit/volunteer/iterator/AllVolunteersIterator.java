package org.nonprofit.volunteer.iterator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (ConcreteIterator): every volunteer, in registration
 * order. It walks a copy taken when it was created, so registering or
 * removing someone half-way through does not break it.
 */
public class AllVolunteersIterator implements VolunteerIterator {
    private final List<Volunteer> volunteers;
    private int position = 0;

    AllVolunteersIterator(Collection<Volunteer> volunteers) {
        this.volunteers = new ArrayList<>(volunteers);
    }

    @Override
    public boolean hasNext() {
        return position < volunteers.size();
    }

    @Override
    public Volunteer next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more volunteers");
        }
        return volunteers.get(position++);
    }
}
