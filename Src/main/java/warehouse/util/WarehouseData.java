package warehouse.util;

import warehouse.Domain.*;
import warehouse.Infrastructure.DataHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Facade for accessing warehouse data from DataHolder, providing business-specific methods.
 */
public class WarehouseData {
    private final DataHolder dataHolder;
    private final Set<String> boxIds = new HashSet<>();
    private String warehouseId = "W1";

    public WarehouseData(DataHolder dataHolder) {
        this.dataHolder = dataHolder;
    }

    /**
     * Clears all data in DataHolder and box IDs.
     */
    public void clear() {
        dataHolder.clear();
        boxIds.clear();
    }

    // Items / SKUs
    public void addItem(Item item) {
        List<Item> items = dataHolder.getData("items");
        items.add(item);
        dataHolder.addData("items", items);
    }

    public boolean isKnownSku(String sku) {
        List<Item> items = dataHolder.getData("items");
        for (Item item : items) {
            if (item.getSku().equals(sku)) {
                return true;
            }
        }
        return false;
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(dataHolder.getData("items"));
    }

    public Item getItem(String sku) {
        List<Item> items = dataHolder.getData("items");
        for (Item item : items) {
            if (item.getSku().equals(sku)) {
                return item;
            }
        }
        return null;
    }

    // Aisles & Bays
    public void addBay(Bay bay) {
        if (!bay.getWarehouseId().equals(warehouseId)) {
            throw new IllegalArgumentException("Unexpected warehouseId on bay: " + bay.getWarehouseId());
        }
        List<Bay> bays = dataHolder.getData("bays");
        bays.add(bay);
        dataHolder.addData("bays", bays);
    }

    public List<Bay> getBays() {
        List<Bay> bays = dataHolder.getData("bays");
        List<Bay> sorted = new ArrayList<>(bays);
        // Sort by aisle index and bay number
        sorted.sort((b1, b2) -> {
            int aisleCompare = Integer.compare(b1.getAisleIndex(), b2.getAisleIndex());
            if (aisleCompare != 0) {
                return aisleCompare;
            }
            return Integer.compare(b1.getBayNumber(), b2.getBayNumber());
        });
        return Collections.unmodifiableList(sorted);
    }

    /**
     * Prints the current state of all bays.
     */
    public void printBayState() {
        for (Bay bay : getBays()) {
            System.out.println("Bay " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): "
                + bay.getBoxIds() + " [SKU=" + bay.getSku() + "]");
        }
    }

    // Wagons
    public void addWagon(Wagon wagon) {
        if (!boxIds.add(wagon.getBoxId())) {
            throw new IllegalStateException("Duplicate boxId: " + wagon.getBoxId());
        }
        List<Wagon> wagons = dataHolder.getData("wagons");
        wagons.add(wagon);
        dataHolder.addData("wagons", wagons);
    }

    public List<Wagon> getWagons() {
        return Collections.unmodifiableList(dataHolder.getData("wagons"));
    }

    // Orders / Returns
    public void addOrder(Order order) {
        List<Order> orders = dataHolder.getData("orders");
        orders.add(order);
        dataHolder.addData("orders", orders);
    }

    public List<Order> getOrders() {
        return Collections.unmodifiableList(dataHolder.getData("orders"));
    }

    public void addReturn(ReturnItem r) {
        List<ReturnItem> returns = dataHolder.getData("returns");
        returns.add(r);
        dataHolder.addData("returns", returns);
    }

    public List<ReturnItem> getReturns() {
        return Collections.unmodifiableList(dataHolder.getData("returns"));
    }

    // Warehouse ID
    public void setWarehouseId(String id) {
        this.warehouseId = id;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    // Utility methods
    public Wagon getWagonByBoxId(String boxId) {
        List<Wagon> wagons = dataHolder.getData("wagons");
        for (Wagon w : wagons) {
            if (w.getBoxId().equals(boxId)) {
                return w;
            }
        }
        return null;
    }

    public void setWagonQuantity(String boxId, int newQty) {
        if (newQty < 0) {
            throw new IllegalArgumentException("newQty cannot be negative for boxId " + boxId);
        }
        List<Wagon> wagons = dataHolder.getData("wagons");
        for (int i = 0; i < wagons.size(); i++) {
            Wagon w = wagons.get(i);
            if (w.getBoxId().equals(boxId)) {
                wagons.set(i, new Wagon(
                    w.getWagonId(), w.getBoxId(), w.getSku(), newQty, w.getExpiryDate(), w.getReceivedAt()
                ));
                dataHolder.addData("wagons", wagons);
                return;
            }
        }
        throw new IllegalArgumentException("boxId not found: " + boxId);
    }

    public Bay getBayByBoxId(String boxId) {
        List<Bay> bays = dataHolder.getData("bays");
        for (Bay bay : bays) {
            if (bay.getBoxIds().contains(boxId)) {
                return bay;
            }
        }
        return null;
    }

    public Bay getBay(String warehouseId, int aisleIndex, int bayNumber) {
        List<Bay> bays = dataHolder.getData("bays");
        for (Bay bay : bays) {
            if (bay.getWarehouseId().equals(warehouseId) &&
                bay.getAisleIndex() == aisleIndex &&
                bay.getBayNumber() == bayNumber) {
                return bay;
            }
        }
        return null;
    }
}