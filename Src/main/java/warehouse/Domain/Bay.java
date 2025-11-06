package warehouse.Domain;

import java.util.ArrayList;
import java.util.List;

public class Bay {
    private final String warehouseId;
    private final int aisleIndex;        // <— was String aisle
    private final int bayNumber;
    private final int capacityBoxes;
    private String sku;
    private final List<String> boxIds = new ArrayList<>();

    public Bay(String warehouseId, int aisleIndex, int bayNumber, int capacityBoxes) {
        this.warehouseId = warehouseId;
        this.aisleIndex = aisleIndex;
        this.bayNumber = bayNumber;
        this.capacityBoxes = capacityBoxes;
    }

    public final String getWarehouseId() { return warehouseId; }
    public final int getAisleIndex() { return aisleIndex; }
    public final int getBayNumber() { return bayNumber; }
    public final int getCapacityBoxes() { return capacityBoxes; }
    public final String getSku() { return sku; }
    public final List<String> getBoxIds() { return new ArrayList<>(boxIds); }
    public final void setSku(String sku) { this.sku = sku; }

    public final boolean addBoxId(String boxId) {
        if (boxIds.contains(boxId)) return false;
        if (boxIds.size() >= capacityBoxes) return false;
        boxIds.add(boxId);
        return true;
    }
    public final boolean removeBoxId(String boxId) {
        if (boxId == null || boxId.isEmpty()) {
            return false; // invalid ID
        }
        return boxIds.remove(boxId);
    }


    public final boolean containsBoxId(String boxId) { return boxIds.contains(boxId); }

    /** Replaces all current boxIds (assumes caller sorted/deduped & respects capacity). */
    public final void setBoxIds(List<String> newBoxIds) {
        boxIds.clear();
        boxIds.addAll(newBoxIds);
    }
}
