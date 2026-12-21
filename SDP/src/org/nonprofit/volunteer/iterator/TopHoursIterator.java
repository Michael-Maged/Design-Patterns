package org.nonprofit.volunteer.iterator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (ConcreteIterator): every volunteer, most logged hours
 * first. Volunteers with equal hours keep the order of the source.
 */
public class TopHoursIterator implements VolunteerIterator {
    private final List<Volunteer> ranked = new ArrayList<>();
    private int position = 0;

    TopHoursIterator(VolunteerIterator source) {
        while (source.hasNext()) {
            ranked.add(source.next());
        }
        // List.sort is stable, so ties stay in the order they came in.
        ranked.sort(Comparator.comparingDouble(Volunteer::getTotalHours).reversed());
    }

    @Override
    public boolean hasNext() {
        return position < ranked.size();
    }

    @Override
    public Volunteer next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more volunteers");
        }
        return ranked.get(position++);
    }
}
