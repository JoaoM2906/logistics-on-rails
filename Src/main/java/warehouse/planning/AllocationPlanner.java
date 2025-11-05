package warehouse.planning;

import warehouse.Domain.Bay;
import warehouse.Domain.Order;
import warehouse.Domain.OrderLine;
import warehouse.Domain.Wagon;
import warehouse.util.WarehouseData;
import warehouse.util.WarehouseDataHolder;

import java.time.LocalDate;
import java.util.*;

/**
 * US02 planner: computes eligibility and allocation plan without mutating inventory.
 * Regras:
 * - Orders: priority ASC, dueDate ASC, orderId ASC
 * - Lines:  lineNo ASC
 * - Para cada line/sku: bays ASC (aisleIndex, bayNumber), boxes em FEFO/FIFO (invariante de US01)
 * - **Box lock**: um boxId físico só pode ser usado numa única (orderId,lineNo) no plano.
 */
public class AllocationPlanner {

    public enum Mode {STRICT, PARTIAL}

    public static final class PlanResult {
        public final List<EligibilityRow> eligibility;
        public final List<AllocationRow> allocations;

        public PlanResult(List<EligibilityRow> eligibility, List<AllocationRow> allocations) {
            this.eligibility = eligibility;
            this.allocations = allocations;
        }
    }

    private final WarehouseData data;

    /**
     * Conjunto de boxes já reservados/consumidos por alguma linha deste plano (não reutilizar).
     */
    private final Set<String> lockedBoxes = new HashSet<>();

    public AllocationPlanner() {
        this.data = WarehouseDataHolder.getInstance().getData();
    }

    /**
     * Entry point: plan all orders currently in WarehouseData.
     */
    public final PlanResult planAll(Mode mode) {
        lockedBoxes.clear(); // novo: começar sempre “inventário virtual” vazio

        // Orders by: priority ASC, dueDate ASC, orderId ASC
        List<Order> orders = new ArrayList<>(data.getOrders().values());
        orders.sort(Comparator
                .comparing(Order::getPriority, Comparator.nullsLast(String::compareTo))
                .thenComparing(Order::getDueDate, Comparator.nullsLast(LocalDate::compareTo))
                .thenComparing(Order::getOrderId));

        List<EligibilityRow> elig = new ArrayList<>();
        List<AllocationRow> allocs = new ArrayList<>();

        for (Order order : orders) {
            // Lines by: lineNo ASC
            List<OrderLine> lines = new ArrayList<>(order.getLines());
            lines.sort(Comparator.comparingInt(OrderLine::getLineNo));

            for (OrderLine line : lines) {
                LinePlanning lp = planLine(order.getOrderId(), line);
                applyMode(mode, lp, elig, allocs);
            }
        }

        // DEBUG extra: verificar se (ainda) existe algum boxId em >1 linha
        Map<String, Set<String>> linesByBox = new HashMap<>();
        for (AllocationRow a : allocs) {
            String keyLine = a.orderId + "#" + a.lineNo;
            linesByBox.computeIfAbsent(a.boxId, k -> new LinkedHashSet<>()).add(keyLine);
        }
        long bad = linesByBox.values().stream().filter(s -> s.size() > 1).count();
        if (bad > 0) {
            System.out.println("[US02 CHECK] boxIds alocados a >1 linha = " + bad);
            System.out.println("[US02 CHECK] Exemplos (máx 10):");
            linesByBox.entrySet().stream()
                    .filter(e -> e.getValue().size() > 1)
                    .limit(10)
                    .forEach(e -> System.out.println("  " + e.getKey() + " -> " + e.getValue()));
            System.out.println("[US02] ERRO DE ALLOCAÇÃO: um boxId físico não pode servir várias linhas/ordens.");
        }

        return new PlanResult(elig, allocs);
    }

    /**
     * Read-only per-line planning com “box lock”.
     */
    private LinePlanning planLine(String orderId, OrderLine line) {
        int requested = line.getQuantity();
        int remaining = requested;
        List<AllocationRow> fragments = new ArrayList<>();

        // Bays for SKU, ordered deterministically: aisleIndex ASC, bayNumber ASC
        List<Bay> bays = data.getBays().stream()
                .filter(b -> Objects.equals(line.getSku(), b.getSku()))
                .sorted(Comparator.comparingInt(Bay::getAisleIndex).thenComparingInt(Bay::getBayNumber))
                .toList();

        for (Bay bay : bays) {
            if (remaining == 0) break;
            // Boxes já vêm FEFO/FIFO por invariante da US01
            for (String boxId : bay.getBoxIds()) {
                if (remaining == 0) break;

                // NOVO: se este box já foi usado noutra linha/ordem, não o podemos reutilizar
                if (lockedBoxes.contains(boxId)) continue;

                Wagon w = data.getWagonByBoxId(boxId);
                if (w == null) continue;

                int available = Math.max(0, w.getQuantity());
                if (available == 0) continue;

                int take = Math.min(remaining, available);

                // Adiciona o fragmento
                fragments.add(new AllocationRow(
                        orderId, line.getLineNo(), line.getSku(), take, boxId,
                        data.getWarehouseId(), bay.getAisleIndex(), bay.getBayNumber()
                ));

                remaining -= take;

                // **Lock do box**: este boxId não pode ser usado noutra (order,line)
                // Nota: Mesmo que “take < available”, o remanescente fica indisponível para OUTRAS linhas neste plano.
                lockedBoxes.add(boxId);
            }
        }

        int allocated = requested - remaining;
        return new LinePlanning(orderId, line.getLineNo(), line.getSku(), requested, allocated, fragments);
    }

    private void applyMode(Mode mode, LinePlanning lp,
                           List<EligibilityRow> elig, List<AllocationRow> allocs) {
        if (mode == Mode.STRICT) {
            if (lp.allocated == lp.requested) {
                elig.add(new EligibilityRow(lp.orderId, lp.lineNo, lp.sku, lp.requested, lp.allocated, EligibilityStatus.ELIGIBLE));
                allocs.addAll(lp.fragments);
            } else {
                elig.add(new EligibilityRow(lp.orderId, lp.lineNo, lp.sku, lp.requested, 0, EligibilityStatus.UNDISPATCHABLE));
                // discard fragments
            }
        } else { // PARTIAL
            if (lp.allocated == 0) {
                elig.add(new EligibilityRow(lp.orderId, lp.lineNo, lp.sku, lp.requested, 0, EligibilityStatus.UNDISPATCHABLE));
            } else if (lp.allocated < lp.requested) {
                elig.add(new EligibilityRow(lp.orderId, lp.lineNo, lp.sku, lp.requested, lp.allocated, EligibilityStatus.PARTIAL));
                allocs.addAll(lp.fragments);
            } else {
                elig.add(new EligibilityRow(lp.orderId, lp.lineNo, lp.sku, lp.requested, lp.allocated, EligibilityStatus.ELIGIBLE));
                allocs.addAll(lp.fragments);
            }
        }
    }

    /**
     * Holder para planeamento por linha (antes de aplicar o modo).
     */
    private static final class LinePlanning {
        final String orderId;
        final int lineNo;
        final String sku;
        final int requested;
        final int allocated;
        final List<AllocationRow> fragments;

        LinePlanning(String orderId, int lineNo, String sku, int requested, int allocated, List<AllocationRow> fragments) {
            this.orderId = orderId;
            this.lineNo = lineNo;
            this.sku = sku;
            this.requested = requested;
            this.allocated = allocated;
            this.fragments = fragments;
        }
    }

    /**
     * Snapshot útil para inspeção.
     */
    public final void debugInventorySnapshot() {
        Map<String, Integer> qtyBySku = new HashMap<>();
        for (Wagon w : data.getWagons()) {
            qtyBySku.merge(w.getSku(), Math.max(0, w.getQuantity()), Integer::sum);
        }

        Map<String, Integer> boxesInBays = new HashMap<>();
        for (Bay b : data.getBays()) {
            String sku = b.getSku();
            if (sku != null && !sku.isEmpty() && !b.getBoxIds().isEmpty()) {
                boxesInBays.merge(sku, b.getBoxIds().size(), Integer::sum);
            }
        }

        System.out.println("\n=== Debug: Inventory Snapshot ===");
        System.out.println("SKU -> total wagon qty ; boxes placed in bays");
        new java.util.TreeSet<>(qtyBySku.keySet()).forEach(sku ->
                System.out.printf("  %s -> qty=%d ; boxesInBays=%d%n",
                        sku, qtyBySku.getOrDefault(sku, 0), boxesInBays.getOrDefault(sku, 0))
        );
        System.out.println("=================================\n");
    }
}
