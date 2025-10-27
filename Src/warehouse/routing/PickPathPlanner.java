package Src.warehouse.routing;

import Src.warehouse.planning.model.PickingLine;
import Src.warehouse.planning.model.TrolleyBatch;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Computes pick paths per trolley (US04) using Strategy A or B.
 * <p>Inputs: TrolleyBatch (from US03). Output: PickPathResult.</p>
 */
public class PickPathPlanner {

    /**
     * Builds a pick path for a single trolley:
     * 1) Merge duplicate bays (same aisle, bay): sum quantities.
     * 2) Sequence by chosen strategy.
     * 3) Compute total distance from (0,0) then between consecutive stops (no return).
     *
     * @param trolley a trolley batch from US03 with its PickingLines
     * @param strategy sequencing strategy (ASCENDING_SWEEP or NEAREST_NEIGHBOUR)
     * @return path and total distance
     * @throws PickPathException when trolley has no lines or invalid coordinates
     */
    public final PickPathResult planForTrolley(TrolleyBatch trolley, PathStrategy strategy) {
        Objects.requireNonNull(trolley, "trolley");
        Objects.requireNonNull(strategy, "strategy");

        List<PickingLine> lines = trolley.getLines();
        if (lines == null || lines.isEmpty()) {
            throw new PickPathException("Trolley has no picking lines.");
        }

        // 1) Merge by (aisle, bay)
        Map<String, Aggregation> byCoord = new HashMap<>();
        for (PickingLine pl : lines) {
            int aisle = pl.getAisle();
            int bay = pl.getBay();
            if (aisle < 0 || bay < 0) throw new PickPathException("Invalid aisle/bay in picking line.");
            String key = aisle + "#" + bay;
            byCoord.computeIfAbsent(key, k -> new Aggregation(aisle, bay))
                    .add(pl);
        }

        List<PickStop> merged = byCoord.values().stream()
                .map(Aggregation::toPickStop)
                .collect(Collectors.toList());

        // 2) Sequence
        List<PickStop> ordered;
        if (strategy == PathStrategy.ASCENDING_SWEEP) {
            ordered = merged.stream()
                    .sorted(Comparator
                            .comparingInt((PickStop s) -> s.coordinate().aisle())
                            .thenComparingInt(s -> s.coordinate().bay()))
                    .collect(Collectors.toList());
        } else {
            ordered = nearestNeighbourOrder(merged);
        }

        // 3) Distance: start at (0,0) then sum D between stops
        int total = 0;
        Coordinate current = new Coordinate(0, 0);
        for (PickStop stop : ordered) {
            total += current.distanceTo(stop.coordinate());
            current = stop.coordinate();
        }

        return new PickPathResult(ordered, total);
    }

    private List<PickStop> nearestNeighbourOrder(List<PickStop> stops) {
        List<PickStop> remaining = new ArrayList<>(stops);
        List<PickStop> result = new ArrayList<>();
        Coordinate current = new Coordinate(0, 0);

        while (!remaining.isEmpty()) {
            PickStop nearest = null;
            int bestDistance = Integer.MAX_VALUE;

            for (PickStop candidate : remaining) {
                int d = current.distanceTo(candidate.coordinate());
                if (d < bestDistance) {
                    bestDistance = d;
                    nearest = candidate;
                }
            }

            if (nearest == null) break;

            result.add(nearest);
            current = nearest.coordinate();
            remaining.remove(nearest);
        }
        return result;
    }


    private static final class Aggregation {
        final int aisle; final int bay;
        int qtySum = 0;
        final List<String> trace = new ArrayList<>();

        Aggregation(int aisle, int bay) { this.aisle = aisle; this.bay = bay; }

        void add(PickingLine pl) {
            qtySum += pl.getQty();
            // trace token kept simple; extend if you want richer audit
            trace.add(pl.getOrderId() + "#" + pl.getLineNo() + "#" + pl.getBoxId());
        }

        PickStop toPickStop() {
            return new PickStop(new Coordinate(aisle, bay), qtySum, trace);
        }
    }
}
