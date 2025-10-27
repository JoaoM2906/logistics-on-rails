package Src.warehouse.test;

import Src.warehouse.routing.Coordinate;
import Src.warehouse.routing.PickStop;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * US04 Routing tests (all-in-one):
 * - Distance model
 * - Strategy A vs B totals (spec example)
 * - Nearest-neighbour ordering
 * - PickStop immutability / merged semantics
 */
class RoutingTest {

    // ---------- Helpers (only for tests) ----------

    private static int totalDistance(Coordinate... seq) {
        int total = 0;
        Coordinate cur = new Coordinate(0, 0);
        for (Coordinate next : seq) {
            total += cur.distanceTo(next);
            cur = next;
        }
        return total;
    }

    private static List<Coordinate> nearestNeighbourOrder(List<Coordinate> input) {
        List<Coordinate> remaining = new ArrayList<>(input);
        List<Coordinate> path = new ArrayList<>();
        Coordinate current = new Coordinate(0, 0);

        while (!remaining.isEmpty()) {
            Coordinate best = null;
            int bestD = Integer.MAX_VALUE;
            for (Coordinate c : remaining) {
                int d = current.distanceTo(c);
                if (d < bestD) {
                    bestD = d;
                    best = c;
                }
            }
            path.add(best);
            current = best;
            remaining.remove(best);
        }
        return path;
    }

    // ---------- Distance model ----------

    @Test
    @DisplayName("Distance: same aisle uses |b1 - b2|")
    void sameAisleDistance() {
        Coordinate c1 = new Coordinate(2, 10);
        Coordinate c2 = new Coordinate(2, 4);
        assertEquals(6, c1.distanceTo(c2));
    }

    @Test
    @DisplayName("Distance: different aisles uses b1 + |a1-a2|*3 + b2")
    void differentAisleDistance() {
        Coordinate c1 = new Coordinate(1, 8);
        Coordinate c2 = new Coordinate(3, 4);
        assertEquals(18, c1.distanceTo(c2)); // 8 + 6 + 4
    }

    @Test
    @DisplayName("Distance: entrance (0,0) to (1,8) equals 11")
    void entranceToAisleBay() {
        assertEquals(11, new Coordinate(0, 0).distanceTo(new Coordinate(1, 8)));
    }

    // ---------- Spec example totals (33 vs 35) ----------

    @Test
    @DisplayName("Strategy A (Ascending): (1,8)->(2,2)->(3,4) totals 33")
    void strategyA_Total33() {
        int total = totalDistance(
                new Coordinate(1, 8),
                new Coordinate(2, 2),
                new Coordinate(3, 4)
        );
        assertEquals(33, total);
    }

    @Test
    @DisplayName("Strategy B (Nearest-Neighbour): (2,2)->(3,4)->(1,8) totals 35")
    void strategyB_Total35() {
        int total = totalDistance(
                new Coordinate(2, 2),
                new Coordinate(3, 4),
                new Coordinate(1, 8)
        );
        assertEquals(35, total);
    }

    // ---------- Nearest-Neighbour ordering ----------

    @Test
    @DisplayName("NN order for {(1,8),(2,2),(3,4)} is (2,2)->(3,4)->(1,8)")
    void nnOrderMatchesSpec() {
        List<Coordinate> ordered = nearestNeighbourOrder(List.of(
                new Coordinate(1, 8),
                new Coordinate(2, 2),
                new Coordinate(3, 4)
        ));
        assertEquals(3, ordered.size());
        assertEquals(2, ordered.get(0).aisle());
        assertEquals(2, ordered.get(0).bay());
        assertEquals(3, ordered.get(1).aisle());
        assertEquals(4, ordered.get(1).bay());
        assertEquals(1, ordered.get(2).aisle());
        assertEquals(8, ordered.get(2).bay());
    }

    // ---------- PickStop immutability / merge semantics ----------

    @Test
    @DisplayName("PickStop holds merged qty and is immutable")
    void pickStopHoldsMergedQty() {
        PickStop s = new PickStop(new Coordinate(2, 5), 17, List.of("o1#1#bA", "o1#1#bB"));
        assertEquals(2, s.coordinate().aisle());
        assertEquals(5, s.coordinate().bay());
        assertEquals(17, s.totalQty());
        assertEquals(2, s.contributing().size());
        assertThrows(UnsupportedOperationException.class, () -> s.contributing().add("x"));
    }
}


