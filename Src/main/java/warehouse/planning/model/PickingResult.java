package warehouse.planning.model;

import java.util.Objects;


public final class PickingResult {

    private final PickingPlan plan;
    private final PlanDiagnostics diagnostics;

    public PickingResult(PickingPlan plan, PlanDiagnostics diagnostics) {
        this.plan = Objects.requireNonNull(plan, "plan");
        this.diagnostics = Objects.requireNonNullElse(diagnostics, PlanDiagnostics.empty());
    }

    public PickingPlan getPlan() {
        return plan;
    }

    public PlanDiagnostics getDiagnostics() {
        return diagnostics;
    }

    @Override
    public String toString() {
        return "PickingResult{" +
                "plan=" + plan +
                ", getDiagnostics=" + diagnostics +
                '}';
    }
}