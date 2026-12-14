package org.nonprofit.donation.proxy;

import java.time.LocalDate;
import java.util.List;

import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.donation.factorymethod.Donation;
import org.nonprofit.donation.factorymethod.DonationCreator;
import org.nonprofit.donation.model.Campaign;
import org.nonprofit.donation.model.DonationForm;
import org.nonprofit.donation.model.DonationType;
import org.nonprofit.donation.model.Donor;

/**
 * PROXY pattern (Subject): everything the screens can ask the Donations
 * module to do. Both the real {@link org.nonprofit.donation.model.DonationService}
 * (RealSubject) and the {@link DonationServiceProxy} (Proxy) implement it, so a
 * screen that holds a {@code DonationOperations} cannot tell which one it has.
 */
public interface DonationOperations {

    // ---- Creators (Factory Method) ----

    void addCreator(DonationCreator creator);

    DonationCreator getCreator(DonationType type);

    // ---- Donors ----

    Donor addDonor(String name, String email, String phone, ContactPreference preferredContact);

    /** @return the donor, or null if the id doesn't exist */
    Donor findDonor(String donorId);

    List<Donor> getDonors();

    Donor updateDonor(String donorId, String name, String email, String phone, ContactPreference preferredContact);

    /** Sensitive: the proxy allows it only for ADMIN or FINANCE. */
    void removeDonor(String donorId);

    // ---- Campaigns ----

    Campaign addCampaign(String name, double goal);

    /** @return the campaign, or null if there is none with that name */
    Campaign findCampaign(String name);

    List<Campaign> getCampaigns();

    // ---- Donations ----

    Donation donate(String donorId, DonationType type, LocalDate date, DonationForm form);

    /** Refuses a date after {@code today}. */
    Donation donate(String donorId, DonationType type, LocalDate date, DonationForm form, LocalDate today);

    /** The type as typed text, e.g. "check" or "in-kind". */
    Donation donate(String donorId, String typeText, LocalDate date, DonationForm form);

    /** @return the donation, or null if the id doesn't exist */
    Donation findDonation(String donationId);

    List<Donation> getDonations();

    // ---- Reports ----

    double getTotalRaised();

    double getTotalFor(DonationType type);

    List<Donor> getTopDonors(int howMany);

    String summaryReport();

    // ---- Documents (Template Method) ----

    String makeReceipt(String donationId, LocalDate issueDate);

    /** Sensitive: the proxy allows it only for ADMIN or FINANCE. */
    String makeTaxStatement(String donorId, int year, LocalDate issueDate);
}
