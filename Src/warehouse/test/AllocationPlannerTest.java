package Src.warehouse.test;

import Src.warehouse.planning.AllocationPlanner;
import Src.warehouse.planning.EligibilityStatus;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Src.warehouse.model.Bay;
import Src.warehouse.model.Order;
import Src.warehouse.model.OrderLine;
import Src.warehouse.model.Wagon;
import Src.warehouse.util.WarehouseData;
import Src.warehouse.util.WarehouseDataHolder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AllocationPlannerTest {

    private WarehouseData data;

    @BeforeEach
    final void reset() {
        data = WarehouseDataHolder.getInstance().getData();
        data.clear();
        data.setWarehouseId("W1");

        // minimal bay grid used across tests
        // We add bays on demand inside helpers to keep each test focused.
    }

    // ---------- Helpers ----------

    private Bay addBay(int aisle, int bayNo, int capacity, String sku, List<String> boxIdsInFEFO) {
        Bay b = new Bay(data.getWarehouseId(), aisle, bayNo, capacity);
        b.setSku(sku);
        if (boxIdsInFEFO != null) b.setBoxIds(boxIdsInFEFO);
        data.addBay(b);
        return b;
    }

    private void addWagon(String wagonId, String boxId, String sku, int qty,
                          LocalDate expiry, Instant receivedAt) {
        data.addWagon(new Wagon(wagonId, boxId, sku, qty, expiry, receivedAt));
    }

    private Order addOrder(String id, String priority, LocalDate due, OrderLine... lines) {
        Order o = new Order(id, due, priority);
        for (OrderLine l : lines) o.addLine(l);
        data.addOrder(o);
        return o;
    }

    // ---------- Tests ----------

    @Test
    final void strict_full_allocation_is_ELIGIBLE_and_keeps_fragments() {
        // FEFO: box A expires earlier than box B
        addBay(1, 1, 10, "SKU1", List.of("A", "B"));
        addWagon("W1", "A", "SKU1", 5, LocalDate.parse("2025-01-01"), Instant.parse("2024-01-01T00:00:00Z"));
        addWagon("W2", "B", "SKU1", 10, LocalDate.parse("2025-02-01"), Instant.parse("2024-01-02T00:00:00Z"));

        addOrder("ORD1", "1", LocalDate.parse("2025-10-21"),
                new OrderLine("ORD1", 1, "SKU1", 7)); // needs 7

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);

        assertEquals(1, res.eligibility.size());
        var e = res.eligibility.get(0);
        assertEquals("ORD1", e.orderId);
        assertEquals(1, e.lineNo);
        assertEquals("SKU1", e.sku);
        assertEquals(7, e.requestedQty);
        assertEquals(7, e.allocatedQty);
        Assertions.assertEquals(EligibilityStatus.ELIGIBLE, e.status);

        // Fragments come in FEFO order: A then B
        assertEquals(2, res.allocations.size());
        assertEquals("A", res.allocations.get(0).boxId);
        assertEquals(5, res.allocations.get(0).qty);
        assertEquals("B", res.allocations.get(1).boxId);
        assertEquals(2, res.allocations.get(1).qty);
    }

    @Test
    final void strict_insufficient_is_UNDISPATCHABLE_and_discards_fragments() {
        addBay(1, 1, 10, "SKU2", List.of("C"));
        addWagon("W3", "C", "SKU2", 3, LocalDate.parse("2025-03-01"), Instant.parse("2024-01-01T00:00:00Z"));

        addOrder("ORD2", "1", LocalDate.parse("2025-10-21"),
                new OrderLine("ORD2", 1, "SKU2", 5)); // needs 5, only 3 available

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);

        assertEquals(1, res.eligibility.size());
        var e = res.eligibility.get(0);
        assertEquals(0, e.allocatedQty);
        assertEquals(EligibilityStatus.UNDISPATCHABLE, e.status);

        // STRICT discards partial fragments entirely
        assertTrue(res.allocations.stream().noneMatch(a -> a.orderId.equals("ORD2")));
    }

    @Test
    final void partial_insufficient_is_PARTIAL_and_keeps_fragments() {
        addBay(1, 1, 10, "SKU3", List.of("D"));
        addWagon("W4", "D", "SKU3", 3, LocalDate.parse("2025-04-01"), Instant.parse("2024-01-01T00:00:00Z"));

        addOrder("ORD3", "1", LocalDate.parse("2025-10-21"),
                new OrderLine("ORD3", 1, "SKU3", 5)); // needs 5, have 3

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.PARTIAL);

        var e = res.eligibility.get(0);
        assertEquals(3, e.allocatedQty);
        assertEquals(EligibilityStatus.PARTIAL, e.status);

        assertEquals(1, res.allocations.size());
        assertEquals("D", res.allocations.get(0).boxId);
        assertEquals(3, res.allocations.get(0).qty);
    }

    @Test
    final void fifo_applies_when_expiry_is_null_ordered_by_receivedAt() {
        // NULL expiry → FIFO by receivedAt asc
        addBay(1, 1, 10, "SKU4", List.of("E1", "E2", "E3"));
        addWagon("W5", "E1", "SKU4", 2, null, Instant.parse("2024-01-01T00:00:00Z"));
        addWagon("W6", "E2", "SKU4", 2, null, Instant.parse("2024-01-02T00:00:00Z"));
        addWagon("W7", "E3", "SKU4", 2, null, Instant.parse("2024-01-03T00:00:00Z"));

        addOrder("ORD4", "1", LocalDate.parse("2025-10-21"),
                new OrderLine("ORD4", 1, "SKU4", 5));

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);

        assertEquals(3, res.allocations.size()); // 2 + 2 + 1
        assertEquals("E1", res.allocations.get(0).boxId);
        assertEquals("E2", res.allocations.get(1).boxId);
        assertEquals("E3", res.allocations.get(2).boxId);
        assertEquals(1, res.allocations.get(2).qty);
    }

    @Test
    final void fefo_by_earliest_expiry_then_received_then_boxId() {
        // Same expiry ordering by receivedAt; tie-break by boxId
        addBay(1, 1, 10, "SKU5", List.of("F1", "F2", "F3"));
        // F1 and F2 share expiry, different receivedAt; F3 later expiry
        addWagon("W8", "F1", "SKU5", 1, LocalDate.parse("2025-01-10"), Instant.parse("2024-01-02T00:00:00Z"));
        addWagon("W9", "F2", "SKU5", 1, LocalDate.parse("2025-01-10"), Instant.parse("2024-01-01T00:00:00Z")); // earlier receivedAt → before F1
        addWagon("W10", "F3", "SKU5", 1, LocalDate.parse("2025-02-01"), Instant.parse("2024-01-01T00:00:00Z"));

        addOrder("ORD5", "1", LocalDate.parse("2025-10-21"),
                new OrderLine("ORD5", 1, "SKU5", 3));

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);

        assertEquals(List.of("F2","F1","F3"),
                List.of(res.allocations.get(0).boxId, res.allocations.get(1).boxId, res.allocations.get(2).boxId));
    }

    @Test
    final void rolls_over_to_next_bay_in_ascending_order() {
        // Two bays for same SKU, ascending: (aisle 1, bay 1) then (aisle 1, bay 2)
        addBay(1, 1, 10, "SKU6", List.of("G1"));
        addBay(1, 2, 10, "SKU6", List.of("G2"));
        addWagon("W11", "G1", "SKU6", 2, LocalDate.parse("2025-01-01"), Instant.parse("2024-01-01T00:00:00Z"));
        addWagon("W12", "G2", "SKU6", 2, LocalDate.parse("2025-01-02"), Instant.parse("2024-01-02T00:00:00Z"));

        addOrder("ORD6", "1", LocalDate.parse("2025-10-21"),
                new OrderLine("ORD6", 1, "SKU6", 3));

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);

        assertEquals(2, res.allocations.size());
        assertEquals("G1", res.allocations.get(0).boxId); // from first bay
        assertEquals("G2", res.allocations.get(1).boxId); // then second bay
        assertEquals(1, res.allocations.get(1).qty);
    }

    @Test
    final void bays_traversed_by_aisle_then_bayNumber() {
        // Order should be (1,2) then (2,1)
        addBay(1, 2, 10, "SKU7", List.of("H1"));
        addBay(2, 1, 10, "SKU7", List.of("H2"));
        addWagon("W13", "H1", "SKU7", 1, LocalDate.parse("2025-01-01"), Instant.parse("2024-01-01T00:00:00Z"));
        addWagon("W14", "H2", "SKU7", 1, LocalDate.parse("2025-01-02"), Instant.parse("2024-01-02T00:00:00Z"));

        addOrder("ORD7", "1", LocalDate.parse("2025-10-21"),
                new OrderLine("ORD7", 1, "SKU7", 2));

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);

        assertEquals(2, res.allocations.size());
        assertEquals(1, res.allocations.get(0).aisleIndex);
        assertEquals(2, res.allocations.get(0).bayNumber);
        assertEquals(2, res.allocations.get(1).aisleIndex);
        assertEquals(1, res.allocations.get(1).bayNumber);
    }

    @Test
    final void orders_sorted_by_priority_dueDate_orderId_and_lines_by_lineNo() {
        // Two orders with different priority/dueDate/orderId; each with two lines
        addBay(1, 1, 10, "SKU8", List.of("I1","I2","I3","I4"));
        addWagon("W15", "I1", "SKU8", 1, LocalDate.parse("2025-01-01"), Instant.parse("2024-01-01T00:00:00Z"));
        addWagon("W16", "I2", "SKU8", 1, LocalDate.parse("2025-01-02"), Instant.parse("2024-01-02T00:00:00Z"));
        addWagon("W17", "I3", "SKU8", 1, LocalDate.parse("2025-01-03"), Instant.parse("2024-01-03T00:00:00Z"));
        addWagon("W18", "I4", "SKU8", 1, LocalDate.parse("2025-01-04"), Instant.parse("2024-01-04T00:00:00Z"));

        // Order A (priority "1"), earlier due date, should be planned before B
        addOrder("ORD-A", "1", LocalDate.parse("2025-01-10"),
                new OrderLine("ORD-A", 2, "SKU8", 1),
                new OrderLine("ORD-A", 1, "SKU8", 1)); // lineNo 1 should be processed before 2

        // Order B (priority "2"), later due date
        addOrder("ORD-B", "2", LocalDate.parse("2025-02-10"),
                new OrderLine("ORD-B", 1, "SKU8", 1),
                new OrderLine("ORD-B", 2, "SKU8", 1));

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);

        // first two allocations belong to ORD-A, in lineNo order 1 then 2; then ORD-B (1 then 2)
        assertEquals("ORD-A", res.allocations.get(0).orderId);
        assertEquals(1, res.allocations.get(0).lineNo);
        assertEquals("ORD-A", res.allocations.get(1).orderId);
        assertEquals(2, res.allocations.get(1).lineNo);
        assertEquals("ORD-B", res.allocations.get(2).orderId);
        assertEquals(1, res.allocations.get(2).lineNo);
        assertEquals("ORD-B", res.allocations.get(3).orderId);
        assertEquals(2, res.allocations.get(3).lineNo);
    }
}
