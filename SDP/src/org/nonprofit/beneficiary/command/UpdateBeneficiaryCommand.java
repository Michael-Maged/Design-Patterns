package org.nonprofit.beneficiary.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.nonprofit.beneficiary.model.Beneficiary;
import org.nonprofit.beneficiary.model.BeneficiaryService;
import org.nonprofit.core.model.ContactPreference;

/**
 * COMMAND pattern (ConcreteCommand): changes a beneficiary's contact and
 * household details. It remembers the old details the first time it runs,
 * so undo can put them back.
 */
public class UpdateBeneficiaryCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final String beneficiaryId;
    private final Details after;
    private Details before;
    /** What changed, worked out after the first run (the model trims what was typed). */
    private List<String> changes;
    private String name = "";

    public UpdateBeneficiaryCommand(BeneficiaryService service, String beneficiaryId, String name, String email,
            String phone, ContactPreference preferredContact, String area, int householdSize) {
        this.service = service;
        this.beneficiaryId = beneficiaryId;
        this.after = new Details(name, email, phone, preferredContact, area, householdSize);
    }

    @Override
    public void execute() {
        Beneficiary beneficiary = service.findBeneficiary(beneficiaryId);
        if (beneficiary == null) {
            throw new IllegalArgumentException("No beneficiary with id " + beneficiaryId);
        }
        if (before == null) {
            before = Details.of(beneficiary);
        }
        after.applyTo(service, beneficiaryId);
        name = beneficiary.getName();
        if (changes == null) {
            changes = before.changesTo(Details.of(beneficiary));
        }
    }

    @Override
    public void undo() {
        before.applyTo(service, beneficiaryId);
    }

    @Override
    public String describe() {
        String what = changes == null ? "details" : String.join(", ", changes);
        return "Update " + beneficiaryId + (name.isEmpty() ? "" : " " + name) + ": "
                + (what.isEmpty() ? "nothing changed" : what);
    }

    /** One full set of the details that can be edited. */
    private static final class Details {
        final String name;
        final String email;
        final String phone;
        final ContactPreference contact;
        final String area;
        final int household;

        Details(String name, String email, String phone, ContactPreference contact, String area, int household) {
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.contact = contact;
            this.area = area;
            this.household = household;
        }

        static Details of(Beneficiary b) {
            return new Details(b.getName(), b.getEmail(), b.getPhone(), b.getPreferredContact(), b.getArea(),
                    b.getHouseholdSize());
        }

        void applyTo(BeneficiaryService service, String beneficiaryId) {
            service.updateBeneficiary(beneficiaryId, name, email, phone, contact, area, household);
        }

        /** e.g. ["area Imbaba -> Giza", "household 2 -> 3"] */
        List<String> changesTo(Details other) {
            List<String> changes = new ArrayList<>();
            change(changes, "name", name, other.name);
            change(changes, "e-mail", email, other.email);
            change(changes, "phone", phone, other.phone);
            change(changes, "contact", contact, other.contact);
            change(changes, "area", area, other.area);
            change(changes, "household", household, other.household);
            return changes;
        }

        private static void change(List<String> changes, String what, Object from, Object to) {
            if (!Objects.equals(from, to)) {
                changes.add(what + " " + shown(from) + " -> " + shown(to));
            }
        }

        private static String shown(Object value) {
            return value == null ? "none" : value.toString();
        }
    }
}
