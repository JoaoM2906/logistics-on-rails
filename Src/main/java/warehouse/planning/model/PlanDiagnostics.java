package warehouse.planning.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;

public final class PlanDiagnostics {

    private static final PlanDiagnostics EMPTY = new PlanDiagnostics(List.of(), List.of());

    private final List<UnschedulableRow> unschedulables;
    private final List<DeferredAllocation> deferredAllocations;

    public PlanDiagnostics(List<UnschedulableRow> unschedulables,
                           List<DeferredAllocation> deferredAllocations) {
        this.unschedulables = List.copyOf(Objects.requireNonNullElse(unschedulables, List.of()));
        this.deferredAllocations = List.copyOf(Objects.requireNonNullElse(deferredAllocations, List.of()));
    }

    public static PlanDiagnostics empty() {
        return EMPTY;
    }

    public List<UnschedulableRow> unschedulables() {
        return unschedulables;
    }

    public List<DeferredAllocation> deferredAllocations() {
        return deferredAllocations;
    }

    public boolean hasUnschedulables() {
        return !unschedulables.isEmpty();
    }

    public boolean hasDeferredAllocations() {
        return !deferredAllocations.isEmpty();
    }

    public boolean isEmpty() {
        return !hasUnschedulables() && !hasDeferredAllocations();
    }

    @Override
    public String toString() {
        if (isEmpty()) {
            return "PlanDiagnostics{}";
        }
        List<String> sections = new ArrayList<>(2);
        if (hasUnschedulables()) sections.add(formatSection("unschedulables", unschedulables));
        if (hasDeferredAllocations()) sections.add(formatSection("deferredAllocations", deferredAllocations));
        return "PlanDiagnostics{" + String.join(", ", sections) + '}';
    }

    private static String formatSection(String label, List<?> values) {
        StringJoiner joiner = new StringJoiner(", ");
        values.forEach(v -> joiner.add(v.toString()));
        return label + "=[" + joiner + ']';
    }

    /** Allocation row that does not fit in an empty trolley when the policy is DEFER. */
    public static final class UnschedulableRow {
        private final String orderId;
        private final int lineNo;
        private final String boxId;
        private final String sku;
        private final int qty;
        private final double weightKg;
        private final double capacityKg;

        public UnschedulableRow(String orderId, int lineNo, String boxId, String sku,
                                int qty, double weightKg, double capacityKg) {
            this.orderId = Objects.requireNonNull(orderId, "orderId");
            this.lineNo = lineNo;
            this.boxId = Objects.requireNonNull(boxId, "boxId");
            this.sku = Objects.requireNonNull(sku, "sku");
            this.qty = qty;
            this.weightKg = weightKg;
            this.capacityKg = capacityKg;
        }

        public String getOrderId() { return orderId; }
        public int getLineNo() { return lineNo; }
        public String getBoxId() { return boxId; }
        public String getSku() { return sku; }
        public int getQty() { return qty; }
        public double getWeightKg() { return weightKg; }
        public double getCapacityKg() { return capacityKg; }

        @Override
        public String toString() {
            return new StringJoiner(", ", "UnschedulableRow[", "]")
                    .add("orderId='" + orderId + '\'')
                    .add("lineNo=" + lineNo)
                    .add("boxId='" + boxId + '\'')
                    .add("sku='" + sku + '\'')
                    .add("qty=" + qty)
                    .add("weightKg=" + weightKg)
                    .add("capacityKg=" + capacityKg)
                    .toString();
        }
    }

    /** Case where the allocation fit in an empty trolley but not in the existing open ones. */
    public static final class DeferredAllocation {
        private final String orderId;
        private final int lineNo;
        private final String boxId;
        private final String sku;
        private final int qty;
        private final double weightKg;
        private final int newTrolleyId;

        public DeferredAllocation(String orderId, int lineNo, String boxId, String sku,
                                  int qty, double weightKg, int newTrolleyId) {
            this.orderId = Objects.requireNonNull(orderId, "orderId");
            this.lineNo = lineNo;
            this.boxId = Objects.requireNonNull(boxId, "boxId");
            this.sku = Objects.requireNonNull(sku, "sku");
            this.qty = qty;
            this.weightKg = weightKg;
            this.newTrolleyId = newTrolleyId;
        }

        public String getOrderId() { return orderId; }
        public int getLineNo() { return lineNo; }
        public String getBoxId() { return boxId; }
        public String getSku() { return sku; }
        public int getQty() { return qty; }
        public double getWeightKg() { return weightKg; }
        public int getNewTrolleyId() { return newTrolleyId; }

        @Override
        public String toString() {
            return new StringJoiner(", ", "DeferredAllocation[", "]")
                    .add("orderId='" + orderId + '\'')
                    .add("lineNo=" + lineNo)
                    .add("boxId='" + boxId + '\'')
                    .add("sku='" + sku + '\'')
                    .add("qty=" + qty)
                    .add("weightKg=" + weightKg)
                    .add("newTrolleyId=" + newTrolleyId)
                    .toString();
        }
    }
}