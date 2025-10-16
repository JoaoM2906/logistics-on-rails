package warehouse.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a bay from bays.csv.
 */
public class Bay {
    private final String warehouseId;
    private final String aisle;
    private final int bayNumber;
    private final int capacityBoxes;
    private String sku; // SKU associado a esta baia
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
    public String getSku() { return sku; }
    public List<String> getBoxIds() { return boxIds; }
    public void setSku(String sku) { this.sku = sku; }


    public boolean addBoxId(String boxId) {
        if (boxIds.size() >= capacityBoxes) return false;
        if (boxIds.contains(boxId)) return false; // evita duplicados
        boxIds.add(boxId);
        return true;
    }

    public boolean containsBoxId(String boxId) {
        return boxIds.contains(boxId);
    }
    public void setBoxIds(List<String> newBoxIds) {
        boxIds.clear();
        boxIds.addAll(newBoxIds);
    }
    public String getBayId() {
        return warehouseId + "-" + aisle + "-" + bayNumber;
    }

    public void displayBayState() {
        System.out.println("Baia " + getBayId() + " (" + sku + "): " + boxIds);
    }

}