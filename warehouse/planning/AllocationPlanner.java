package warehouse.planning;

import warehouse.model.Bay;
import warehouse.model.Order;
import warehouse.model.OrderLine;
import warehouse.model.Wagon;
import warehouse.util.WarehouseData;
import warehouse.util.WarehouseDataHolder;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * US02 planner: computes eligibility and allocation plan without mutating inventory.
 * Traversal:
 *  - Orders: priority ASC, dueDate ASC, orderId ASC
 *  - Lines:  lineNo ASC
 *  - For each line/sku: bays ASC (aisleIndex, bayNumber), boxes in FEFO/FIFO order (invariant from US01)
 */
public class AllocationPlanner {

    public enum Mode { STRICT, PARTIAL }

    public static final class PlanResult {
        public final List<EligibilityRow> eligibility;
        public final List<AllocationRow> allocations;
        public PlanResult(List<EligibilityRow> eligibility, List<AllocationRow> allocations) {
            this.eligibility = eligibility;
            this.allocations = allocations;
        }
    }

    private final WarehouseData data;

    public AllocationPlanner() {
        this.data = WarehouseDataHolder.getInstance().getData();
    }

    /** Entry point: plan all orders currently in WarehouseData. */
    public PlanResult planAll(Mode mode) {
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
        return new PlanResult(elig, allocs);
    }

    /** Read-only per-line planning. */
    private LinePlanning planLine(String orderId, OrderLine line) {
        int requested = line.getQuantity();
        int remaining = requested;
        List<AllocationRow> fragments = new ArrayList<>();

        // Bays for SKU, ordered deterministically: aisleIndex ASC, bayNumber ASC
        List<Bay> bays = data.getBays().stream()
                .filter(b -> Objects.equals(line.getSku(), b.getSku()))
                .sorted(Comparator.comparingInt(Bay::getAisleIndex).thenComparingInt(Bay::getBayNumber))
                .collect(Collectors.toList());

        for (Bay bay : bays) {
            if (remaining == 0) break;
            // Boxes are already FEFO/FIFO sorted by US01 invariant
            for (String boxId : bay.getBoxIds()) {
                if (remaining == 0) break;
                Wagon w = data.getWagonByBoxId(boxId);
                if (w == null) continue;
                int available = Math.max(0, w.getQuantity());
                if (available == 0) continue;

                int take = Math.min(remaining, available);
                fragments.add(new AllocationRow(orderId, line.getLineNo(), line.getSku(), take, boxId,
                        data.getWarehouseId(), bay.getAisleIndex(), bay.getBayNumber()));
                remaining -= take;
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

    /** Holder for per-line planning before mode is applied. */
    private static final class LinePlanning {
        final String orderId; final int lineNo; final String sku;
        final int requested; final int allocated; final List<AllocationRow> fragments;
        LinePlanning(String orderId, int lineNo, String sku, int requested, int allocated, List<AllocationRow> fragments) {
            this.orderId = orderId; this.lineNo = lineNo; this.sku = sku;
            this.requested = requested; this.allocated = allocated; this.fragments = fragments;
        }
    }
    public void debugInventorySnapshot() {
        Map<String,Integer> qtyBySku = new HashMap<>();
        for (warehouse.model.Wagon w : data.getWagons()) {
            qtyBySku.merge(w.getSku(), Math.max(0, w.getQuantity()), Integer::sum);
        }

        Map<String,Integer> boxesInBays = new HashMap<>();
        for (warehouse.model.Bay b : data.getBays()) {
            String sku = b.getSku();
            if (sku != null && !sku.isEmpty() && !b.getBoxIds().isEmpty()) {
                boxesInBays.merge(sku, b.getBoxIds().size(), Integer::sum);
            }
        }

        System.out.println("\n=== Debug: Inventory Snapshot ===");
        System.out.println("SKU -> total wagon qty ; boxes placed in bays");
        new java.util.TreeSet<>(qtyBySku.keySet()).forEach(sku ->
                System.out.printf("  %s -> qty=%d ; boxesInBays=%d%n",
                        sku, qtyBySku.getOrDefault(sku,0), boxesInBays.getOrDefault(sku,0))
        );
        System.out.println("=================================\n");
    }

}
