package Src.warehouse.model;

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

    public String getWarehouseId() { return warehouseId; }
    public int getAisleIndex() { return aisleIndex; }
    public int getBayNumber() { return bayNumber; }
    public int getCapacityBoxes() { return capacityBoxes; }
    public String getSku() { return sku; }
    public List<String> getBoxIds() { return new ArrayList<>(boxIds); }
    public void setSku(String sku) { this.sku = sku; }

    public boolean addBoxId(String boxId) {
        if (boxIds.contains(boxId)) return false;
        if (boxIds.size() >= capacityBoxes) return false;
        boxIds.add(boxId);
        return true;
    }
    public String removeBoxId(int index) {
        if (index < 0 || index >= boxIds.size()) return null;
        return boxIds.remove(index);
    }


    public boolean containsBoxId(String boxId) { return boxIds.contains(boxId); }

    /** Replaces all current boxIds (assumes caller sorted/deduped & respects capacity). */
    public void setBoxIds(List<String> newBoxIds) {
        boxIds.clear();
        boxIds.addAll(newBoxIds);
    }
}
