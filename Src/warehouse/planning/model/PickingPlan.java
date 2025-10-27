package Src.warehouse.planning.model;

import java.util.*;

/**
 * PickingPlan: immutable trolley container.
 * <p>
 * Guard US03:
  * - Only applied when enforceDeferGuard=true (i.e., DEFER policy).
  * - Validates that each physical allocation (orderId#lineNo#boxId) appears in at most one TrolleyBatch.
 * <p>
 * In SPLIT, repeating (orderId#lineNo#boxId) across multiple trolleys is EXPECTABLE, so the guard is turned off.
 * <p>
 * Also supports report metadata:
 *  - Unschedulable in DEFER (total row weight > trolley capacity)
 *  - Deferred Skips (lines deferred due to lack of space on already open trolleys)
 */
public class PickingPlan {
    private final List<TrolleyBatch> trolleys;
    private final boolean enforceDeferGuard;

    // --- Report metadata (optional) ---
    private final List<UnschedulableRow> unschedulables; // impossible rows in DEFER
    private final List<DeferredSkip> deferredSkips;       // "skipped due to capacity" events

    /** Original constructor (backwards compatibility). Guard off; no metadata. */
    public PickingPlan(List<TrolleyBatch> trolleys) {
        this(trolleys, false, Collections.emptyList(), Collections.emptyList());
    }

    /** Constructor with guard control; no metadata. */
    public PickingPlan(List<TrolleyBatch> trolleys, boolean enforceDeferGuard) {
        this(trolleys, enforceDeferGuard, Collections.emptyList(), Collections.emptyList());
    }

    /** Constructor with metadata; guard off by default. */
    public PickingPlan(List<TrolleyBatch> trolleys,
                       List<UnschedulableRow> unschedulables,
                       List<DeferredSkip> deferredSkips) {
        this(trolleys, false, unschedulables, deferredSkips);
    }

    /** Complete constructor (guard + metadata). */
    public PickingPlan(List<TrolleyBatch> trolleys,
                       boolean enforceDeferGuard,
                       List<UnschedulableRow> unschedulables,
                       List<DeferredSkip> deferredSkips) {
        // defensive copies
        this.trolleys = new ArrayList<>(Objects.requireNonNull(trolleys, "trolleys"));
        this.enforceDeferGuard = enforceDeferGuard;
        this.unschedulables = List.copyOf(Objects.requireNonNullElse(unschedulables, Collections.emptyList()));
        this.deferredSkips = List.copyOf(Objects.requireNonNullElse(deferredSkips, Collections.emptyList()));

        // ---- GUARD US03 (only in DEFER): allocation (order#line#box) cannot be in >1 trolley ----
        if (this.enforceDeferGuard) {
            // key=(order#line#box) -> trolleyId
            Map<String, Integer> firstSeenAt = new LinkedHashMap<>();
            List<String> dups = new ArrayList<>();

            outer:
            for (TrolleyBatch tb : this.trolleys) {
                for (PickingLine pl : tb.getLines()) {
                    String key = pl.getOrderId() + "#" + pl.getLineNo() + "#" + pl.getBoxId();
                    Integer prev = firstSeenAt.putIfAbsent(key, tb.getId());
                    if (prev != null && !prev.equals(tb.getId())) {
                        dups.add(String.format("%s (trolleys %d & %d)", key, prev, tb.getId()));
                        if (dups.size() >= 10) break outer; // limit message size
                    }
                }
            }

            if (!dups.isEmpty()) {
                // count total occurrences per allocation
                Map<String, Integer> counts = new LinkedHashMap<>();
                for (TrolleyBatch tb : this.trolleys) {
                    for (PickingLine pl : tb.getLines()) {
                        String key = pl.getOrderId() + "#" + pl.getLineNo() + "#" + pl.getBoxId();
                        counts.merge(key, 1, Integer::sum);
                    }
                }
                StringBuilder sb = new StringBuilder("[US03 GUARD/PickingPlan] allocation (order#line#box) divided by several trolleys: ");
                int shown = 0;
                for (Map.Entry<String, Integer> e : counts.entrySet()) {
                    if (e.getValue() > 1) {
                        if (shown++ > 0) sb.append(", ");
                        sb.append(e.getKey()).append(" x").append(e.getValue());
                        if (shown >= 10) break;
                    }
                }
                if (counts.values().stream().anyMatch(v -> v > 1)) {
                    sb.append(counts.size() - shown > 0 ? " ..." : "");
                }
                throw new IllegalStateException(sb.toString());
            }
        }
        // -------------------------------------------------------------------------
    }

    public final List<TrolleyBatch> getTrolleys() {
        return Collections.unmodifiableList(trolleys);
    }

    public final int getTrolleyCount() {
        return trolleys.size();
    }

    /** Rows impossible in DEFER (total weight > trolley capacity). */
    public final List<UnschedulableRow> getUnschedulables() {
        return unschedulables;
    }

    /** Events "skipped due to capacity" (in case we decide to store instead of just printing). */
    public final List<DeferredSkip> getDeferredSkips() {
        return deferredSkips;
    }

    // ========= Metadata Types (Immutable) =========

    /** Represents an allocation row that does not fit in an empty trolley when the policy is DEFER. */
    public static final class UnschedulableRow {
        private final String orderId;
        private final int lineNo;
        private final String boxId;
        private final String sku;
        private final int qty;
        private final double weightKg;
        private final double capacityKg;

        public UnschedulableRow(String orderId, int lineNo, String boxId, String sku, int qty, double weightKg, double capacityKg) {
            this.orderId = Objects.requireNonNull(orderId);
            this.lineNo = lineNo;
            this.boxId = Objects.requireNonNull(boxId);
            this.sku = Objects.requireNonNull(sku);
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
    }

    /** Represents a case where the row fit into an empty trolley but not into an open one , a new one was opened. */
    public static final class DeferredSkip {
        private final String orderId;
        private final int lineNo;
        private final String boxId;
        private final String sku;
        private final int qty;
        private final double weightKg;
        private final int newTrolleyId;

        public DeferredSkip(String orderId, int lineNo, String boxId, String sku, int qty, double weightKg, int newTrolleyId) {
            this.orderId = Objects.requireNonNull(orderId);
            this.lineNo = lineNo;
            this.boxId = Objects.requireNonNull(boxId);
            this.sku = Objects.requireNonNull(sku);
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
    }
}
