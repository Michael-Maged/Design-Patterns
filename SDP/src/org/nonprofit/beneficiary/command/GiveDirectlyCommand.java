package org.nonprofit.beneficiary.command;

import java.time.LocalDate;

import org.nonprofit.beneficiary.model.BeneficiaryService;
import org.nonprofit.beneficiary.model.Distribution;

/**
 * COMMAND pattern (ConcreteCommand): hands units straight to one need.
 * Undo takes the units back; redo gives the same distribution (same id) again.
 */
public class GiveDirectlyCommand implements BeneficiaryCommand {
    private final BeneficiaryService service;
    private final String needId;
    private final int units;
    private final String program;
    private final LocalDate date;
    private Distribution made;

    public GiveDirectlyCommand(BeneficiaryService service, String needId, int units, String program,
            LocalDate date) {
        this.service = service;
        this.needId = needId;
        this.units = units;
        this.program = program;
        this.date = date;
    }

    @Override
    public void execute() {
        if (made == null) {
            made = service.giveDirectly(needId, units, program, date);
        } else {
            service.restoreDistribution(made);
        }
    }

    @Override
    public void undo() {
        service.revokeDistribution(made);
    }

    @Override
    public String describe() {
        if (made == null) {
            return "Give " + units + " unit(s) to " + needId;
        }
        return String.format("Give %s: %d x %s to %s (%s, %s)", made.getId(), made.getQuantity(), made.getCategory(),
                made.getBeneficiary().getName(), needId, made.getProgram());
    }

    /** @return the distribution, or null before the first run */
    public Distribution getDistribution() {
        return made;
    }
}
