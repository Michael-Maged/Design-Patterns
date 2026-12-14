package org.nonprofit.beneficiary.command;

import java.time.LocalDate;

import org.nonprofit.beneficiary.model.BeneficiaryService;
import org.nonprofit.beneficiary.model.Need;
import org.nonprofit.beneficiary.model.Urgency;

/**
 * COMMAND pattern (ConcreteCommand): records a need for a beneficiary.
 * Undo removes the need; redo puts the same need (same id) back. A HIGH
 * need alerts the volunteers only the first time, not again on redo.
 */
public class AddNeedCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final String beneficiaryId;
    private final String category;
    private final int quantity;
    private final Urgency urgency;
    private final LocalDate requestedOn;
    private Need need;

    public AddNeedCommand(BeneficiaryService service, String beneficiaryId, String category, int quantity,
            Urgency urgency, LocalDate requestedOn) {
        this.service = service;
        this.beneficiaryId = beneficiaryId;
        this.category = category;
        this.quantity = quantity;
        this.urgency = urgency;
        this.requestedOn = requestedOn;
    }

    @Override
    public void execute() {
        if (need == null) {
            need = service.addNeed(beneficiaryId, category, quantity, urgency, requestedOn);
        } else {
            service.restoreNeed(need);
        }
    }

    @Override
    public void undo() {
        service.removeNeed(need.getId());
    }

    @Override
    public String describe() {
        if (need == null) {
            return "Add a need: " + quantity + " x " + category + " for " + beneficiaryId;
        }
        return String.format("Add %s: %d x %s (%s) for %s", need.getId(), need.getQuantity(), need.getCategory(),
                need.getUrgency(), need.getBeneficiary().getName());
    }

    /** @return the need, or null before the first run */
    public Need getNeed() {
        return need;
    }
}
