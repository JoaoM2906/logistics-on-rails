package warehouse.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a bay from bays.csv.
 */
public final class Bay {
    private final String warehouseId;
    private final String aisle;
    private final int bayNumber;
    private final int capacityBoxes;
    private final List<String> boxIds = new ArrayList<>(); // Track unique boxIds

    public Bay(String warehouseId, String aisle, int bayNumber, int capacityBoxes) {
        this.warehouseId = warehouseId;
        this.aisle = aisle;
        this.bayNumber = bayNumber;
        this.capacityBoxes = capacityBoxes;
    }

    public String getWarehouseId() { return warehouseId; }
    public String getAisle() { return aisle; }
    public int getBayNumber() { return bayNumber; }
    public int getCapacityBoxes() { return capacityBoxes; }
    public List<String> getBoxIds() { return new ArrayList<>(boxIds); }

    public boolean addBoxId(String boxId) {
        if (boxIds.size() >= capacityBoxes) return false;
        boxIds.add(boxId);
        return true;
    }

    public boolean containsBoxId(String boxId) {
        return boxIds.contains(boxId);
    }
}