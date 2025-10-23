package warehouse.planning;

import warehouse.planning.adapter.AllocationView;
import warehouse.planning.model.PickingLine;
import warehouse.planning.model.PickingPlan;
import warehouse.planning.model.TrolleyBatch;

import java.util.*;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * Planeia picking em trolleys, cumprindo US ESINF 03:
 * - Heurísticas: FF, FFD, BFD
 * - Políticas: SPLIT ou DEFER
 * - Saída: nº trolleys, utilização, e plano detalhado (orderId, lineNo, aisle, bay, boxId, sku, qty)
 */
public class PickingPlanner {

    public PickingPlan plan(List<? extends AllocationView> allocations,
                            ToDoubleFunction<String> unitWeightFn,
                            double trolleyCapacityKg,
                            PackingHeuristic heuristic,
                            SplitPolicy splitPolicy) {

        if (trolleyCapacityKg <= 0) throw new IllegalArgumentException("trolleyCapacityKg deve ser > 0");
        Objects.requireNonNull(allocations, "allocations");
        Objects.requireNonNull(unitWeightFn, "unitWeightFn");
        Objects.requireNonNull(heuristic, "heuristic");
        Objects.requireNonNull(splitPolicy, "splitPolicy");

        // Transformar allocations em itens planeáveis
        List<PlanItem> items = allocations.stream().map(av -> {
            double uw = unitWeightFn.applyAsDouble(av.sku());
            if (uw <= 0) throw new IllegalArgumentException("Unit weight inválido para SKU " + av.sku());
            return new PlanItem(av, uw);
        }).collect(Collectors.toList());

        // Ordenação por heurística
        List<PlanItem> ordered;
        switch (heuristic) {
            case FF:
                ordered = items;
                break;
            case FFD:
            case BFD: // BFD também varre por peso decrescente; a escolha do trolley é que é "best fit"
                ordered = items.stream()
                        .sorted(Comparator.comparingDouble(PlanItem::totalWeight).reversed()
                                .thenComparing(pi -> pi.av.orderId())
                                .thenComparingInt(pi -> pi.av.lineNo()))
                        .collect(Collectors.toList());
                break;
            default:
                throw new IllegalStateException("Heurística desconhecida: " + heuristic);
        }

        List<TrolleyBatch> trolleys = new ArrayList<>();
        int nextTrolleyId = 1;

        for (PlanItem item : ordered) {
            int remainingQty = item.av.qty();

            while (remainingQty > 0) {
                if (splitPolicy == SplitPolicy.DEFER) {
                    // Procura trolley onde cabe TUDO
                    TrolleyBatch tb = findBatchForDefer(trolleys, item, remainingQty, heuristic);
                    if (tb == null) {
                        tb = new TrolleyBatch(nextTrolleyId++, trolleyCapacityKg);
                        trolleys.add(tb);
                    }
                    tb.addLine(toPickingLine(item, remainingQty));
                    remainingQty = 0;
                } else { // SPLIT
                    // 1º tentar caber inteiro
                    TrolleyBatch tbWhole = findBatchForDefer(trolleys, item, remainingQty, heuristic);
                    if (tbWhole != null) {
                        tbWhole.addLine(toPickingLine(item, remainingQty));
                        remainingQty = 0;
                        continue;
                    }
                    // Se não cabe inteiro, tentar caber PARTE
                    TrolleyBatch tbPartial = findBatchForPartial(trolleys, item, heuristic);
                    if (tbPartial != null) {
                        int maxQty = maxQtyThatFits(tbPartial, item.unitWeight);
                        if (maxQty <= 0) {
                            // Cria novo trolley e coloca o que couber
                            TrolleyBatch tb = new TrolleyBatch(nextTrolleyId++, trolleyCapacityKg);
                            trolleys.add(tb);
                            int maxNew = maxQtyThatFits(tb, item.unitWeight);
                            int q = Math.min(maxNew, remainingQty);
                            if (q <= 0) throw new IllegalStateException("Capacidade de trolley insuficiente para unidade mínima.");
                            tb.addLine(toPickingLine(item, q));
                            remainingQty -= q;
                        } else {
                            int q = Math.min(maxQty, remainingQty);
                            tbPartial.addLine(toPickingLine(item, q));
                            remainingQty -= q;
                        }
                    } else {
                        // Nenhum tem espaço -> cria novo e coloca o que couber
                        TrolleyBatch tb = new TrolleyBatch(nextTrolleyId++, trolleyCapacityKg);
                        trolleys.add(tb);
                        int maxNew = maxQtyThatFits(tb, item.unitWeight);
                        int q = Math.min(maxNew, remainingQty);
                        if (q <= 0) throw new IllegalStateException("Capacidade de trolley insuficiente para unidade mínima.");
                        tb.addLine(toPickingLine(item, q));
                        remainingQty -= q;
                    }
                }
            }
        }

        return new PickingPlan(trolleys);
    }

    // ===== Helpers =====

    private static class PlanItem {
        final AllocationView av;
        final double unitWeight;
        PlanItem(AllocationView av, double unitWeight) { this.av = av; this.unitWeight = unitWeight; }
        double totalWeight() { return av.qty() * unitWeight; }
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

    private TrolleyBatch findBatchForDefer(List<TrolleyBatch> trolleys,
                                           PlanItem item, int qty,
                                           PackingHeuristic heuristic) {
        double w = qty * item.unitWeight;
        if (trolleys.isEmpty()) return null;

        if (heuristic == PackingHeuristic.BFD) {
            double bestSlack = Double.POSITIVE_INFINITY;
            TrolleyBatch best = null;
            for (TrolleyBatch tb : trolleys) {
                if (tb.canFit(w)) {
                    double slack = (tb.getCapacityKg() - (tb.getUsedKg() + w));
                    if (slack < bestSlack - 1e-9) { bestSlack = slack; best = tb; }
                }
            }
            return best;
        } else {
            for (TrolleyBatch tb : trolleys) if (tb.canFit(w)) return tb; // FF
            return null;
        }
    }

    private TrolleyBatch findBatchForPartial(List<TrolleyBatch> trolleys,
                                             PlanItem item,
                                             PackingHeuristic heuristic) {
        if (trolleys.isEmpty()) return null;
        if (heuristic == PackingHeuristic.BFD) {
            double bestSlack = Double.POSITIVE_INFINITY;
            TrolleyBatch best = null;
            double w = item.unitWeight; // tentativa com 1 unidade
            for (TrolleyBatch tb : trolleys) {
                if (tb.canFit(w)) {
                    double slack = (tb.getCapacityKg() - (tb.getUsedKg() + w));
                    if (slack < bestSlack - 1e-9) { bestSlack = slack; best = tb; }
                }
            }
            return best;
        } else {
            for (TrolleyBatch tb : trolleys) if (maxQtyThatFits(tb, item.unitWeight) > 0) return tb;
            return null;
        }
    }

    private int maxQtyThatFits(TrolleyBatch tb, double unitWeight) {
        double remaining = tb.getCapacityKg() - tb.getUsedKg();
        if (remaining <= 0) return 0;
        return (int) Math.floor(remaining / unitWeight + 1e-9);
    }
}
