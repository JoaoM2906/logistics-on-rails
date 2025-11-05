package warehouse.Domain;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

public class Aisle {
    private final String warehouseId;
    private final int index; // positional index (1..N)
    // order bays by bayNumber inside an aisle
    private final NavigableMap<Integer, Bay> baysByNumber = new ConcurrentSkipListMap<>();

    public Aisle(String warehouseId, int index) {
        this.warehouseId = warehouseId;
        this.index = index;
    }

    public final String getWarehouseId() { return warehouseId; }
    public final int getIndex() { return index; }

    public final Collection<Bay> getBays() {
        return Collections.unmodifiableCollection(baysByNumber.values());
    }

    public final Optional<Bay> getBay(int bayNumber) {
        return Optional.ofNullable(baysByNumber.get(bayNumber));
    }

    /** Adds a bay; enforces uniqueness by bayNumber within this aisle. */
    public final void addBay(Bay bay) {
        if (!Objects.equals(bay.getWarehouseId(), warehouseId))
            throw new IllegalArgumentException("Bay Src.main.warehouse mismatch");
        if (bay.getAisleIndex() != index)
            throw new IllegalArgumentException("Bay aisle index mismatch");
        if (baysByNumber.putIfAbsent(bay.getBayNumber(), bay) != null)
            throw new IllegalArgumentException("Duplicate bay number " + bay.getBayNumber() + " in aisle " + index);
    }


}
