package org.nonprofit.beneficiary.command;

import org.nonprofit.beneficiary.model.Beneficiary;
import org.nonprofit.beneficiary.model.BeneficiaryService;

/**
 * COMMAND pattern (ConcreteCommand): removes a beneficiary and their open
 * needs. It keeps the removed beneficiary, so undo puts them back with the
 * same id and the same needs.
 */
public class RemoveBeneficiaryCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final String beneficiaryId;
    private Beneficiary removed;

    public RemoveBeneficiaryCommand(BeneficiaryService service, String beneficiaryId) {
        this.service = service;
        this.beneficiaryId = beneficiaryId;
    }

    @Override
    public void execute() {
        Beneficiary beneficiary = service.findBeneficiary(beneficiaryId);
        if (beneficiary == null) {
            throw new IllegalArgumentException("No beneficiary with id " + beneficiaryId);
        }
        // Refuses someone who has received anything, before anything changes.
        service.removeBeneficiary(beneficiaryId);
        removed = beneficiary;
    }

    @Override
    public void undo() {
        service.restoreBeneficiary(removed);
    }

    @Override
    public String describe() {
        if (removed == null) {
            return "Remove " + beneficiaryId;
        }
        int needs = removed.getNeeds().size();
        return "Remove " + beneficiaryId + " " + removed.getName()
                + (needs == 0 ? "" : " and " + needs + " need(s)");
    }
}
