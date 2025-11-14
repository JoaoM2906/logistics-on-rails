package warehouse.planning.model;

import java.util.*;

/**
 * PickingPlan: immutable trolley container.
 * <p>
 * Guard US03:
  * - Only applied when enforceDeferGuard=true (i.e., DEFER policy).
  * - Validates that each physical allocation (orderId#lineNo#boxId) appears in at most one TrolleyBatch.
 * <p>
 * In SPLIT, repeating (orderId#lineNo#boxId) across multiple trolleys is EXPECTABLE, so the guard is turned off.

 */
public class PickingPlan {
    private final List<TrolleyBatch> trolleys;
    private final boolean enforceDeferGuard;

    /** Constructor with guard disabled (default behaviour). */
    public PickingPlan(List<TrolleyBatch> trolleys) {
        this(trolleys, false);
    }

    /** Constructor allowing the caller to enforce the DEFER guard. */
    public PickingPlan(List<TrolleyBatch> trolleys, boolean enforceDeferGuard) {
        this.trolleys = new ArrayList<>(Objects.requireNonNull(trolleys, "trolleys must not be null"));
        this.enforceDeferGuard = enforceDeferGuard;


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

    public List<TrolleyBatch> getTrolleys() {
        return Collections.unmodifiableList(trolleys);
    }

    public int getTrolleyCount() {
        return trolleys.size();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("PickingPlan{");
        sb.append("trolleys=");
        if (trolleys.isEmpty()) {
            sb.append("[]");
        } else {
            sb.append('[');
            for (int i = 0; i < trolleys.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(trolleys.get(i));
            }
            sb.append(']');
        }
        sb.append('}');
        return sb.toString();
}}

