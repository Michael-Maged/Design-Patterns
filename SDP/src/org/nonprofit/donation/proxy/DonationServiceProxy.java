package org.nonprofit.donation.proxy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.core.security.Role;
import org.nonprofit.core.security.Session;
import org.nonprofit.core.security.User;
import org.nonprofit.donation.factorymethod.Donation;
import org.nonprofit.donation.factorymethod.DonationCreator;
import org.nonprofit.donation.model.Campaign;
import org.nonprofit.donation.model.DonationForm;
import org.nonprofit.donation.model.DonationService;
import org.nonprofit.donation.model.DonationType;
import org.nonprofit.donation.model.Donor;

/**
 * PROXY pattern (Proxy, a protection proxy): stands in front of the real
 * {@link DonationService} (RealSubject) and has the same interface,
 * {@link DonationOperations} (Subject), so the screens use it without knowing.
 *
 * Before passing a call on it checks who is signed in ({@link Session}):
 * {@link #removeDonor} and {@link #makeTaxStatement} need {@link Role#ADMIN}
 * or {@link Role#FINANCE}; anyone else gets an {@link AccessDeniedException}
 * and the real service is never called. Every other operation is allowed.
 *
 * Every call, allowed or denied, is written to an audit log
 * ({@link #getAuditLog()}), which the Donations admin tab shows.
 * {@link DonationService} itself is unchanged.
 */
public class DonationServiceProxy implements DonationOperations {
    /** The roles that may do the sensitive (financial) operations. */
    private static final Role[] FINANCIAL_ROLES = { Role.ADMIN, Role.FINANCE };

    private final DonationService realService;
    private final List<AuditEntry> auditLog = new ArrayList<>();

    public DonationServiceProxy(DonationService realService) {
        if (realService == null) {
            throw new IllegalArgumentException("The donation service is required");
        }
        this.realService = realService;
    }

    // ======================= Audit log =======================

    /** Every call so far, oldest first (newest last). Read-only. */
    public synchronized List<AuditEntry> getAuditLog() {
        return Collections.unmodifiableList(new ArrayList<>(auditLog));
    }

    /** Only the denied attempts, oldest first. Read-only. */
    public synchronized List<AuditEntry> getDeniedEntries() {
        List<AuditEntry> denied = new ArrayList<>();
        for (AuditEntry entry : auditLog) {
            if (!entry.isAllowed()) {
                denied.add(entry);
            }
        }
        return Collections.unmodifiableList(denied);
    }

    // ======================= Sensitive operations (role check) =======================

    @Override
    public void removeDonor(String donorId) {
        checkFinancialRole("removeDonor(" + donorId + ")", "removing a donor");
        realService.removeDonor(donorId);
    }

    @Override
    public String makeTaxStatement(String donorId, int year, LocalDate issueDate) {
        checkFinancialRole("makeTaxStatement(" + donorId + ", " + year + ")", "printing a tax statement");
        return realService.makeTaxStatement(donorId, year, issueDate);
    }

    // ======================= Everything else (logged, then passed on) =======================

    @Override
    public void addCreator(DonationCreator creator) {
        allow("addCreator(" + (creator == null ? null : creator.getType()) + ")");
        realService.addCreator(creator);
    }

    @Override
    public DonationCreator getCreator(DonationType type) {
        allow("getCreator(" + type + ")");
        return realService.getCreator(type);
    }

    @Override
    public Donor addDonor(String name, String email, String phone, ContactPreference preferredContact) {
        allow("addDonor(" + name + ")");
        return realService.addDonor(name, email, phone, preferredContact);
    }

    @Override
    public Donor findDonor(String donorId) {
        allow("findDonor(" + donorId + ")");
        return realService.findDonor(donorId);
    }

    @Override
    public List<Donor> getDonors() {
        allow("getDonors()");
        return realService.getDonors();
    }

    @Override
    public Donor updateDonor(String donorId, String name, String email, String phone,
            ContactPreference preferredContact) {
        allow("updateDonor(" + donorId + ")");
        return realService.updateDonor(donorId, name, email, phone, preferredContact);
    }

    @Override
    public Campaign addCampaign(String name, double goal) {
        allow("addCampaign(" + name + ")");
        return realService.addCampaign(name, goal);
    }

    @Override
    public Campaign findCampaign(String name) {
        allow("findCampaign(" + name + ")");
        return realService.findCampaign(name);
    }

    @Override
    public List<Campaign> getCampaigns() {
        allow("getCampaigns()");
        return realService.getCampaigns();
    }

    @Override
    public Donation donate(String donorId, DonationType type, LocalDate date, DonationForm form) {
        allow("donate(" + donorId + ", " + type + ")");
        return realService.donate(donorId, type, date, form);
    }

    @Override
    public Donation donate(String donorId, DonationType type, LocalDate date, DonationForm form, LocalDate today) {
        allow("donate(" + donorId + ", " + type + ")");
        return realService.donate(donorId, type, date, form, today);
    }

    @Override
    public Donation donate(String donorId, String typeText, LocalDate date, DonationForm form) {
        allow("donate(" + donorId + ", " + typeText + ")");
        return realService.donate(donorId, typeText, date, form);
    }

    @Override
    public Donation findDonation(String donationId) {
        allow("findDonation(" + donationId + ")");
        return realService.findDonation(donationId);
    }

    @Override
    public List<Donation> getDonations() {
        allow("getDonations()");
        return realService.getDonations();
    }

    @Override
    public double getTotalRaised() {
        allow("getTotalRaised()");
        return realService.getTotalRaised();
    }

    @Override
    public double getTotalFor(DonationType type) {
        allow("getTotalFor(" + type + ")");
        return realService.getTotalFor(type);
    }

    @Override
    public List<Donor> getTopDonors(int howMany) {
        allow("getTopDonors(" + howMany + ")");
        return realService.getTopDonors(howMany);
    }

    @Override
    public String summaryReport() {
        allow("summaryReport()");
        return realService.summaryReport();
    }

    @Override
    public String makeReceipt(String donationId, LocalDate issueDate) {
        allow("makeReceipt(" + donationId + ")");
        return realService.makeReceipt(donationId, issueDate);
    }

    // ======================= Helpers =======================

    /** Logs the call as denied and throws, unless the signed-in user is ADMIN or FINANCE. */
    private void checkFinancialRole(String operation, String what) {
        if (!Session.hasRole(FINANCIAL_ROLES)) {
            record(operation, false);
            User user = Session.currentUser();
            throw new AccessDeniedException(what + " needs the ADMIN or FINANCE role ("
                    + (user == null ? "nobody is signed in"
                            : "signed in as " + user.getUsername() + ", role " + user.getRole()) + ")");
        }
        record(operation, true);
    }

    private void allow(String operation) {
        record(operation, true);
    }

    private synchronized void record(String operation, boolean allowed) {
        User user = Session.currentUser();
        auditLog.add(new AuditEntry(LocalDateTime.now(),
                user == null ? AuditEntry.NOBODY : user.getUsername(),
                user == null ? null : user.getRole(),
                operation, allowed));
    }
}
