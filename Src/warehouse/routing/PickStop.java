package Src.warehouse.routing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a merged stop in a pick path (one bay location, aggregated qty).
 * Keeps a lightweight trace of contributing picking lines (optional).
 */
public class PickStop {
    private final Coordinate coordinate;
    private final int totalQty;
    private final List<String> contributing; // optional: "orderId#lineNo#boxId" for traceability

    public PickStop(Coordinate coordinate, int totalQty, List<String> contributing) {
        if (coordinate == null) throw new IllegalArgumentException("coordinate");
        if (totalQty <= 0) throw new IllegalArgumentException("totalQty must be > 0");
        this.coordinate = coordinate;
        this.totalQty = totalQty;
        this.contributing = contributing == null ? List.of() : new ArrayList<>(contributing);
    }

    public final Coordinate coordinate() { return coordinate; }
    public final int totalQty() { return totalQty; }
    public final List<String> contributing() { return Collections.unmodifiableList(contributing); }

    @Override public final String toString() { return coordinate + " qty=" + totalQty; }
}
