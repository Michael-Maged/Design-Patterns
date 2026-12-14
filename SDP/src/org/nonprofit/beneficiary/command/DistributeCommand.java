package org.nonprofit.beneficiary.command;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.nonprofit.beneficiary.model.BeneficiaryService;
import org.nonprofit.beneficiary.model.Distribution;

/**
 * COMMAND pattern (ConcreteCommand): shares out limited stock with the
 * current allocation STRATEGY.
 *
 * Undo takes back every unit it gave, so each need is exactly as it was.
 * Redo hands out the same distributions again (same ids, same shares), even
 * if the allocation rule has been changed since: it repeats what happened,
 * it does not share the stock out a second time.
 */
public class DistributeCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final String program;
    private final String category;
    private final int units;
    private final LocalDate date;
    private List<Distribution> made;
    private String rule;

    public DistributeCommand(BeneficiaryService service, String program, String category, int units,
            LocalDate date) {
        this.service = service;
        this.program = program;
        this.category = category;
        this.units = units;
        this.date = date;
    }

    @Override
    public void execute() {
        if (made == null) {
            String ruleInUse = service.getStrategy().name();
            made = service.distribute(program, category, units, date);
            rule = ruleInUse;
        } else {
            for (Distribution d : made) {
                service.restoreDistribution(d);
            }
        }
    }

    @Override
    public void undo() {
        // Newest first, the reverse of the order they were made.
        for (int i = made.size() - 1; i >= 0; i--) {
            service.revokeDistribution(made.get(i));
        }
    }

    @Override
    public String describe() {
        if (made == null) {
            return "Distribute " + units + " x " + category;
        }
        int given = 0;
        List<String> who = new ArrayList<>();
        for (Distribution d : made) {
            given += d.getQuantity();
            who.add(d.getBeneficiary().getName() + " (" + d.getQuantity() + ")");
        }
        String first = made.isEmpty() ? category : made.get(0).getCategory();
        String where = made.isEmpty() ? program : made.get(0).getProgram();
        return String.format("Distribute %d x %s (%s, %s): %d given to %s", units, first, where, rule, given,
                who.isEmpty() ? "nobody" : String.join(", ", who));
    }

    /** @return what was handed out (empty before the first run) */
    public List<Distribution> getDistributions() {
        return made == null ? List.of() : new ArrayList<>(made);
    }
}
