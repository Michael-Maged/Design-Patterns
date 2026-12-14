package org.nonprofit.beneficiary.command;

import org.nonprofit.beneficiary.model.Beneficiary;
import org.nonprofit.beneficiary.model.BeneficiaryService;

/**
 * COMMAND pattern (ConcreteCommand): registers a beneficiary.
 * Undo removes them again; redo puts the same beneficiary (same id) back.
 */
public class RegisterBeneficiaryCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final Beneficiary beneficiary;
    private boolean doneBefore;

    /** @param beneficiary a new beneficiary (the constructor has already checked the details) */
    public RegisterBeneficiaryCommand(BeneficiaryService service, Beneficiary beneficiary) {
        if (beneficiary == null) {
            throw new IllegalArgumentException("Beneficiary is required");
        }
        this.service = service;
        this.beneficiary = beneficiary;
    }

    @Override
    public void execute() {
        if (doneBefore) {
            service.restoreBeneficiary(beneficiary);
        } else {
            service.registerBeneficiary(beneficiary);
            doneBefore = true;
        }
    }

    @Override
    public void undo() {
        service.removeBeneficiary(beneficiary.getId());
    }

    @Override
    public String describe() {
        return String.format("Register %s %s (%s, household of %d)", beneficiary.getId(), beneficiary.getName(),
                beneficiary.getArea(), beneficiary.getHouseholdSize());
    }

    public Beneficiary getBeneficiary() {
        return beneficiary;
    }
}
