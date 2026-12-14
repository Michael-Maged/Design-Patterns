package org.nonprofit.beneficiary.command;

import java.util.ArrayList;
import java.util.List;

import org.nonprofit.beneficiary.model.BeneficiaryService;
import org.nonprofit.beneficiary.model.Need;
import org.nonprofit.beneficiary.model.Urgency;

/**
 * COMMAND pattern (ConcreteCommand): changes a need's quantity and urgency.
 * It remembers the old values the first time it runs; undo puts them back.
 * Only the first run can raise an URGENT_NEED alert, so undo and redo do
 * not alert the volunteers again.
 */
public class UpdateNeedCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final String needId;
    private final int newQuantity;
    private final Urgency newUrgency;
    private Integer oldQuantity;
    private Urgency oldUrgency;

    public UpdateNeedCommand(BeneficiaryService service, String needId, int quantity, Urgency urgency) {
        this.service = service;
        this.needId = needId;
        this.newQuantity = quantity;
        this.newUrgency = urgency;
    }

    @Override
    public void execute() {
        if (oldQuantity == null) {
            Need need = service.findNeed(needId);
            if (need == null) {
                throw new IllegalArgumentException("No need with id " + needId);
            }
            int quantity = need.getQuantity();
            Urgency urgency = need.getUrgency();
            service.updateNeed(needId, newQuantity, newUrgency);
            oldQuantity = quantity;   // kept only once the update succeeded
            oldUrgency = urgency;
        } else {
            service.revertNeed(needId, newQuantity, newUrgency);
        }
    }

    @Override
    public void undo() {
        service.revertNeed(needId, oldQuantity, oldUrgency);
    }

    @Override
    public String describe() {
        if (oldQuantity == null) {
            return "Update " + needId;
        }
        List<String> changes = new ArrayList<>();
        if (oldQuantity != newQuantity) {
            changes.add("quantity " + oldQuantity + " -> " + newQuantity);
        }
        if (oldUrgency != newUrgency) {
            changes.add("urgency " + oldUrgency + " -> " + newUrgency);
        }
        return "Update " + needId + ": " + (changes.isEmpty() ? "nothing changed" : String.join(", ", changes));
    }
}
