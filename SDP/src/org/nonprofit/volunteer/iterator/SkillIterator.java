package org.nonprofit.volunteer.iterator;

import org.nonprofit.volunteer.model.Volunteer;

/**
 * ITERATOR pattern (ConcreteIterator): only volunteers with the given skill
 * ("First Aid" also finds "first aid").
 */
public class SkillIterator extends FilteringIterator {
    private final String skill;

    SkillIterator(VolunteerIterator source, String skill) {
        super(source);
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Skill is required");
        }
        this.skill = skill;
    }

    @Override
    protected boolean accepts(Volunteer volunteer) {
        return volunteer.hasSkill(skill);
    }
}
