package warehouse.planning;

import warehouse.planning.adapter.AllocationView;
import warehouse.planning.model.PickingLine;
import warehouse.planning.model.PickingPlan;
import warehouse.planning.model.PickingResult;
import warehouse.planning.model.PlanDiagnostics;
import warehouse.planning.model.PlanDiagnostics.DeferredAllocation;
import warehouse.planning.model.PlanDiagnostics.UnschedulableRow;
import warehouse.planning.model.TrolleyBatch;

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

    public PickingResult plan(List<? extends AllocationView> allocations,
                                    ToDoubleFunction<String> unitWeightFn,
                                    double trolleyCapacityKg,
                                    PackingHeuristic heuristic,
                                    SplitPolicy splitPolicy) {

        if (trolleyCapacityKg <= 0) throw new IllegalArgumentException("trolleyCapacityKg must be > 0");
        Objects.requireNonNull(allocations, "allocations");
        Objects.requireNonNull(unitWeightFn, "unitWeightFn");
        Objects.requireNonNull(heuristic, "heuristic");
        Objects.requireNonNull(splitPolicy, "splitPolicy");

        final List<UnschedulableRow> unschedulables = new ArrayList<>();
        final List<DeferredAllocation> deferredAllocations = new ArrayList<>();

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
                            unschedulables.add(new UnschedulableRow(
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
        final List<PlanItem> ordered = orderPlanItems(items, heuristic);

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
                    deferredAllocations.add(new DeferredAllocation(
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

        PickingPlan plan = new PickingPlan(trolleys, splitPolicy == SplitPolicy.DEFER);
        PlanDiagnostics diagnostics = new PlanDiagnostics(unschedulables, deferredAllocations);
        return new PickingResult(plan, diagnostics);
    }

    // ===== Helpers =====

    private static class PlanItem {
        final AllocationView av;
        final double unitWeight;
        PlanItem(AllocationView av, double unitWeight) { this.av = av; this.unitWeight = unitWeight; }
        final double totalWeight() { return av.qty() * unitWeight; }
    }

    /**
     * Ordena as linhas de planeamento de acordo com a heurística selecionada:
     * <ul>
     *     <li><strong>FF</strong> – mantém a ordem original das alocações.</li>
     *     <li><strong>FFD</strong> – ordena por peso total decrescente antes de aplicar o first-fit.</li>
     *     <li><strong>BFD</strong> – também ordena por peso total decrescente; a diferença em relação ao FFD surge
     *     quando escolhemos o trolley, onde aplicamos a estratégia best-fit.</li>
     * </ul>
     */
    private List<PlanItem> orderPlanItems(List<PlanItem> items, PackingHeuristic heuristic) {
        switch (heuristic) {
            case FF:
                // Mantemos a ordem original das alocações; o first-fit percorre-as sequencialmente.
                return new ArrayList<>(items);
            case FFD:
                // First Fit Decreasing — ordena por peso total decrescente antes de aplicar first-fit.
                return copySortedByDecreasingWeight(items);
            case BFD:
                // Best Fit Decreasing — usa a mesma ordenação decrescente; o best-fit ocorre na escolha do trolley.
                return copySortedByDecreasingWeight(items);
            default:
                throw new IllegalStateException("Unknown heuristic: " + heuristic);
        }
    }

    private List<PlanItem> copySortedByDecreasingWeight(List<PlanItem> items) {
        List<PlanItem> ordered = new ArrayList<>(items);
        ordered.sort(DECREASING_TOTAL_WEIGHT);
        return ordered;
    }

    private static final Comparator<PlanItem> DECREASING_TOTAL_WEIGHT = Comparator
            .comparingDouble(PlanItem::totalWeight).reversed()
            .thenComparing(pi -> pi.av.orderId())
            .thenComparingInt(pi -> pi.av.lineNo())
            .thenComparing(pi -> pi.av.boxId());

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
}
