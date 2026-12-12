package org.nonprofit.app.facade;

import java.util.Locale;

/**
 * The numbers on the admin dashboard, collected from all five modules by
 * {@link NonProfitFacade#dashboardSummary}. A record, so the screens only read it.
 */
public record DashboardSummary(
        double totalRaised,
        int donors,
        int donations,
        int volunteers,
        int openTasks,
        int upcomingEvents,
        int attendees,
        int beneficiaries,
        int openNeeds,
        int messagesSent,
        int users) {

    /** The summary as lines of text, for the console and the demo. */
    public String toText() {
        return String.join(System.lineSeparator(),
                String.format(Locale.ROOT, "Money raised     : $%,.2f from %d donation(s) by %d donor(s)",
                        totalRaised, donations, donors),
                String.format(Locale.ROOT, "Volunteers       : %d (%d open task(s))", volunteers, openTasks),
                String.format(Locale.ROOT, "Events           : %d upcoming, %d attendee(s) on file", upcomingEvents,
                        attendees),
                String.format(Locale.ROOT, "Beneficiaries    : %d (%d open need(s))", beneficiaries, openNeeds),
                String.format(Locale.ROOT, "Messages sent    : %d", messagesSent),
                String.format(Locale.ROOT, "System users     : %d", users));
    }
}
