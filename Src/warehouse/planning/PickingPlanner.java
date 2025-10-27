package Src.warehouse.planning;

import Src.warehouse.planning.adapter.AllocationView;
import Src.warehouse.planning.model.PickingLine;
import Src.warehouse.planning.model.PickingPlan;
import Src.warehouse.planning.model.TrolleyBatch;

import java.util.*;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * US ESINF 03 — Picking Planner
 * Heuristics: FF, FFD, BFD
 * Policies:
 * - SPLIT: can divide the same (orderId, lineNo, boxId) across multiple trolleys (slice qty).
 * - DEFER: do not slice; the entire allocation must fit on a single trolley.
 */
public class PickingPlanner {

    private static final double EPS = 1e-9;

    public final PickingPlan plan(List<? extends AllocationView> allocations,
                                  ToDoubleFunction<String> unitWeightFn,
                                  double trolleyCapacityKg,
                                  PackingHeuristic heuristic,
                                  SplitPolicy splitPolicy) {

        if (trolleyCapacityKg <= 0) throw new IllegalArgumentException("trolleyCapacityKg deve ser > 0");
        Objects.requireNonNull(allocations, "allocations");
        Objects.requireNonNull(unitWeightFn, "unitWeightFn");
        Objects.requireNonNull(heuristic, "heuristic");
        Objects.requireNonNull(splitPolicy, "splitPolicy");

        System.out.println("DEBUG PickingPlanner v3 — splitPolicy=" + splitPolicy + ", heuristic=" + heuristic);


        final List<PickingPlan.UnschedulableRow> unschedulables = new ArrayList<>();
        final List<PickingPlan.DeferredSkip> deferredSkips = new ArrayList<>();

        // 1) Map allocations -> PlanItems (and collect "unschedulable" in DEFER)
        final List<PlanItem> items = allocations.stream().map(av -> {
                    double uw = unitWeightFn.applyAsDouble(av.sku());
                    if (uw <= 0) {
                        throw new IllegalArgumentException("Invalid unit weight for SKU " + av.sku());
                    }
                    // (Common rule) a unit must fit on a trolley
                    if (uw > trolleyCapacityKg + EPS) {
                        String msg = String.format("[US03] Unit too heavy: SKU %s weighs %.2fkg > cap=%.2fkg",
                                av.sku(), uw, trolleyCapacityKg);
                        throw new IllegalStateException(msg);
                    }
                    // (Only DEFER) if the entire allocation doesn't fit on an empty trolley, we mark "unschedulable"
                    if (splitPolicy == SplitPolicy.DEFER) {
                        double totalW = uw * av.qty();
                        if (totalW > trolleyCapacityKg + EPS) {
                            System.out.printf(
                                    "[US03] unschedulable in DEFER (row weight > capacity): order=%s line=%d sku=%s box=%s qty=%d weight=%.2f cap=%.2f%n",
                                    av.orderId(), av.lineNo(), av.sku(), av.boxId(), av.qty(), totalW, trolleyCapacityKg
                            );
                            unschedulables.add(new PickingPlan.UnschedulableRow(
                                    av.orderId(), av.lineNo(), av.boxId(), av.sku(), av.qty(), totalW, trolleyCapacityKg
                            ));
                            return null; // this item is outside the packing
                        }
                    }
                    return new PlanItem(av, uw);
                })
                .filter(Objects::nonNull) // remove unschedulables from packing
                .collect(Collectors.toList());

        // 2) Sorting by heuristics
        final List<PlanItem> ordered;
        switch (heuristic) {
            case FF:
                ordered = items; // maintain input order
                break;
            case FFD:
            case BFD:
                ordered = items.stream()
                        .sorted(Comparator
                                .comparingDouble(PlanItem::totalWeight).reversed()
                                .thenComparing(pi -> pi.av.orderId())
                                .thenComparingInt(pi -> pi.av.lineNo())
                                .thenComparing(pi -> pi.av.boxId()))
                        .collect(Collectors.toList());
                break;
            default:
                throw new IllegalStateException("Unknown heuristic: " + heuristic);
        }

        // 3) Construction of the plan
        final List<TrolleyBatch> trolleys = new ArrayList<>();
        int nextTrolleyId = 1;

        // In DEFER, the same allocation (order#line#box) cannot go to >1 trolley.
        final Set<String> usedAllocIfDefer = splitPolicy == SplitPolicy.DEFER ? new HashSet<>() : null;

        for (PlanItem item : ordered) {
            final AllocationView av = item.av;

            if (splitPolicy == SplitPolicy.DEFER) {
                // Guard: physical allocation (order#line#box) cannot repeat between trolleys
                String key = av.orderId() + "#" + av.lineNo() + "#" + av.boxId();
                if (!usedAllocIfDefer.add(key)) {
                    throw new IllegalStateException(String.format(
                            "[US03 GUARD/DEFER] allocation %s has already been allocated to another trolley.", key));
                }

                // Entire allocation in a single trolley
                double w = av.qty() * item.unitWeight;
                TrolleyBatch tb = chooseTrolley(trolleys, w, heuristic);
                if (tb == null) {
                    // No current trolley can take the entire allocation => open a new one and register "skipped"
                    System.out.printf(
                            "[US03] skipped due to capacity: order=%s line=%d sku=%s box=%s qty=%d weight=%.2f -> new trolley%n",
                            av.orderId(), av.lineNo(), av.sku(), av.boxId(), av.qty(), w
                    );
                    deferredSkips.add(new PickingPlan.DeferredSkip(
                            av.orderId(), av.lineNo(), av.boxId(), av.sku(), av.qty(), w, nextTrolleyId
                    ));
                    tb = new TrolleyBatch(nextTrolleyId++, trolleyCapacityKg);
                    if (!tb.canFit(w)) {
                        String msg = String.format(
                                "[US03] Unexpected error: allocation does not fit in empty trolley (%.2fkg of %.2fkg).",
                                w, trolleyCapacityKg);
                        throw new IllegalStateException(msg);
                    }
                    trolleys.add(tb);
                }
                tb.addLine(toPickingLine(item, av.qty()));
                continue;
            }

            // ==== SPLIT ====
            int remaining = av.qty();

            while (remaining > 0) {
                double wAll = remaining * item.unitWeight;

                // 1) Does it fit entirely into an existing one?
                TrolleyBatch tbWhole = chooseTrolley(trolleys, wAll, heuristic);
                if (tbWhole != null) {
                    tbWhole.addLine(toPickingLine(item, remaining));
                    remaining = 0;
                    break;
                }

                // 2) Look for a trolley that can fit at least 1 unit
                TrolleyBatch tbPartial = chooseTrolleyForOneUnit(trolleys, item.unitWeight, heuristic);
                if (tbPartial == null) {
                    // 3) None with space -> new trolley
                    tbPartial = new TrolleyBatch(nextTrolleyId++, trolleyCapacityKg);
                    trolleys.add(tbPartial);
                }

                int maxQty = maxQtyThatFits(tbPartial, item.unitWeight);
                int q = Math.min(maxQty, remaining);
                if (q <= 0) {
                    String msg = String.format(
                            "[US03] Unexpected capacity error: unit %.2fkg did not fit in trolley id=%d",
                            item.unitWeight, tbPartial.getId());
                    throw new IllegalStateException(msg);
                }

                // LOG of "partial allocation" — only when we actually split the row
                if (q < remaining) {
                    logPartial(av.orderId(), av.lineNo(), av.sku(), av.boxId(),
                            q, remaining - q, tbPartial.getId(), item.unitWeight);
                }

                tbPartial.addLine(toPickingLine(item, q));
                remaining -= q;
            }
        }

        // 4) Post-validations (only DEFER — SPLIT allows spreading allocations across multiple trolleys)
        if (splitPolicy == SplitPolicy.DEFER) {
            final List<String> viol = findAllocationSplitsAcrossTrolleys(trolleys, 10);
            if (!viol.isEmpty()) {
                int extra = countAllocationSplitExtras(trolleys) - viol.size();
                String msg = "[US03 GUARD/DEFER] allocation (order#line#box) divided by several trolleys: "
                        + String.join(", ", viol)
                        + (extra > 0 ? " ... (+" + extra + " more)" : "");
                throw new IllegalStateException(msg);
            }
        }

        // 5) Report “unschedulable in DEFER” (console)
        if (!unschedulables.isEmpty()) {
            System.out.println();
            System.out.println("=== Unschedulable in DEFER (row weight > trolley capacity) ===");
            for (PickingPlan.UnschedulableRow r : unschedulables) {
                System.out.printf("order=%s line=%d box=%s sku=%s qty=%d weight=%.2fkg > cap=%.2fkg%n",
                        r.getOrderId(), r.getLineNo(), r.getBoxId(), r.getSku(), r.getQty(), r.getWeightKg(), r.getCapacityKg());
            }
        }


        return new PickingPlan(trolleys, splitPolicy == SplitPolicy.DEFER, unschedulables, deferredSkips);
    }

    // ===== Helpers =====

    private static class PlanItem {
        final AllocationView av;
        final double unitWeight;
        PlanItem(AllocationView av, double unitWeight) { this.av = av; this.unitWeight = unitWeight; }
        final double totalWeight() { return av.qty() * unitWeight; }
    }

    private PickingLine toPickingLine(PlanItem item, int qty) {
        return new PickingLine(
                item.av.orderId(),
                item.av.lineNo(),
                item.av.sku(),
                qty,
                item.av.boxId(),
                item.av.aisle(),
                item.av.bay(),
                item.unitWeight
        );
    }

    /** FF/FFD: first fit; BFD: tightest fit. */
    private TrolleyBatch chooseTrolley(List<TrolleyBatch> trolleys, double weight, PackingHeuristic heuristic) {
        if (trolleys.isEmpty()) return null;
        if (heuristic == PackingHeuristic.BFD) {
            double bestSlack = Double.POSITIVE_INFINITY;
            TrolleyBatch best = null;
            for (TrolleyBatch tb : trolleys) {
                if (tb.canFit(weight)) {
                    double slack = tb.getCapacityKg() - (tb.getUsedKg() + weight);
                    if (slack < bestSlack - EPS ||
                            (Math.abs(slack - bestSlack) <= EPS && (best == null || tb.getId() < best.getId()))) {
                        bestSlack = slack;
                        best = tb;
                    }
                }
            }
            return best;
        } else {
            for (TrolleyBatch tb : trolleys) if (tb.canFit(weight)) return tb;
            return null;
        }
    }

    /** Choose trolley where at least 1 unit fits (FF/BFD). */
    private TrolleyBatch chooseTrolleyForOneUnit(List<TrolleyBatch> trolleys, double unitWeight, PackingHeuristic heuristic) {
        if (trolleys.isEmpty()) return null;
        if (heuristic == PackingHeuristic.BFD) {
            double bestSlack = Double.POSITIVE_INFINITY;
            TrolleyBatch best = null;
            for (TrolleyBatch tb : trolleys) {
                if (tb.canFit(unitWeight)) {
                    double slack = tb.getCapacityKg() - (tb.getUsedKg() + unitWeight);
                    if (slack < bestSlack - EPS ||
                            (Math.abs(slack - bestSlack) <= EPS && (best == null || tb.getId() < best.getId()))) {
                        bestSlack = slack;
                        best = tb;
                    }
                }
            }
            return best;
        } else {
            for (TrolleyBatch tb : trolleys) if (tb.canFit(unitWeight)) return tb;
            return null;
        }
    }

    private int maxQtyThatFits(TrolleyBatch tb, double unitWeight) {
        double remaining = tb.getCapacityKg() - tb.getUsedKg();
        if (remaining <= 0) return 0;
        return (int) Math.floor(remaining / unitWeight + EPS);
    }

    // Guards for DEFER (allocation cannot spread across multiple trolleys)
    private List<String> findAllocationSplitsAcrossTrolleys(List<TrolleyBatch> trolleys, int max) {
        Map<String, Integer> first = new HashMap<>(); // key=(order#line#box) -> trolleyId
        List<String> dups = new ArrayList<>();
        outer:
        for (TrolleyBatch tb : trolleys) {
            for (PickingLine pl : tb.getLines()) {
                String key = pl.getOrderId() + "#" + pl.getLineNo() + "#" + pl.getBoxId();
                Integer prev = first.putIfAbsent(key, tb.getId());
                if (prev != null && !prev.equals(tb.getId())) {
                    dups.add(String.format("%s (trolleys %d & %d)", key, prev, tb.getId()));
                    if (dups.size() >= max) break outer;
                }
            }
        }
        return dups;
    }

    private int countAllocationSplitExtras(List<TrolleyBatch> trolleys) {
        Map<String, Integer> first = new HashMap<>();
        int c = 0;
        for (TrolleyBatch tb : trolleys) {
            for (PickingLine pl : tb.getLines()) {
                String key = pl.getOrderId() + "#" + pl.getLineNo() + "#" + pl.getBoxId();
                Integer prev = first.putIfAbsent(key, tb.getId());
                if (prev != null && !prev.equals(tb.getId())) c++;
            }
        }
        return c;
    }

    // ===== Logging util =====
    private void logPartial(String orderId, int lineNo, String sku, String boxId,
                            int placedQty, int remainingAfter, int trolleyId, double unitWeight) {
        double placedW = placedQty * unitWeight;
        System.out.printf(
                "[US03] partial allocation (SPLIT): order=%s line=%d sku=%s box=%s placed=%d (%.2fkg) remaining=%d -> trolley #%d%n",
                orderId, lineNo, sku, boxId, placedQty, placedW, remainingAfter, trolleyId
        );
    }
}
