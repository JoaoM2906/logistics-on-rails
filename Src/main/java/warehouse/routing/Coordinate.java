package warehouse.routing;

/** Immutable 2D Src.main.warehouse coordinate using (aisle, bay). */
public class Coordinate {
    private final int aisle; // logical aisle index (1..N)
    private final int bay;   // logical bay number (1..M)

    public Coordinate(int aisle, int bay) {
        if (aisle < 0 || bay < 0) throw new IllegalArgumentException("Coordinates must be non-negative.");
        this.aisle = aisle;
        this.bay = bay;
    }

    public final int aisle() { return aisle; }
    public final int bay() { return bay; }

    /** Distance per USEI04: spacing between aisles is 3; no return to entrance. */
    public final int distanceTo(Coordinate other) {
        if (other == null) throw new IllegalArgumentException("other cannot be null");
        if (this.aisle == other.aisle)
            return Math.abs(this.bay - other.bay);
        return this.bay + Math.abs(this.aisle - other.aisle) * 3 + other.bay;
    }

    @Override public final String toString() { return "(" + aisle + "," + bay + ")"; }
}
