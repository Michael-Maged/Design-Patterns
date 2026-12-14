package org.nonprofit.beneficiary.command;

import org.nonprofit.beneficiary.model.BeneficiaryService;
import org.nonprofit.beneficiary.model.Need;

/**
 * COMMAND pattern (ConcreteCommand): removes a need nothing has been given
 * against. It keeps the removed need, so undo puts it back with the same id.
 */
public class RemoveNeedCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final String needId;
    private Need removed;

    public RemoveNeedCommand(BeneficiaryService service, String needId) {
        this.service = service;
        this.needId = needId;
    }

    @Override
    public void execute() {
        Need need = service.findNeed(needId);
        if (need == null) {
            throw new IllegalArgumentException("No need with id " + needId);
        }
        service.removeNeed(needId); // refuses a need that has been partly met
        removed = need;
    }

    @Override
    public void undo() {
        service.restoreNeed(removed);
    }

    @Override
    public String describe() {
        if (removed == null) {
            return "Remove " + needId;
        }
        return String.format("Remove %s: %d x %s for %s", needId, removed.getQuantity(), removed.getCategory(),
                removed.getBeneficiary().getName());
    }
}
