package Src.warehouse.util;

import Src.warehouse.model.*;

import java.util.*;

public class WarehouseData {
    private final Map<String, Item> items = new HashMap<>();
    private final Set<String> knownSkus = new HashSet<>();
    private final Map<Integer, Aisle> aisles = new HashMap<>();  // <— new
    private final List<Wagon> wagons = new ArrayList<>();
    private final Map<String, Order> orders = new HashMap<>();
    private final List<ReturnItem> returns = new ArrayList<>();
    private final Set<String> boxIds = new HashSet<>();

    private String warehouseId = "W1"; // set this appropriately during load if needed

    public final void clear() {
        items.clear();
        knownSkus.clear();
        aisles.clear();
        wagons.clear();
        orders.clear();
        returns.clear();
        boxIds.clear();
    }

    // Items / SKUs
    public final void addItem(Item item) {
        items.put(item.getSku(), item);
        knownSkus.add(item.getSku());
    }
    public final boolean isKnownSku(String sku) { return knownSkus.contains(sku); }
    public final Map<String, Item> getItems() { return Collections.unmodifiableMap(items); }

    // Aisles & Bays
    public final Aisle getOrCreateAisle(int index) {
        return aisles.computeIfAbsent(index, i -> new Aisle(warehouseId, i));
    }

    public final void addBay(Bay bay) {
        if (!Objects.equals(bay.getWarehouseId(), warehouseId))
            throw new IllegalArgumentException("Unexpected warehouseId on bay: " + bay.getWarehouseId());
        getOrCreateAisle(bay.getAisleIndex()).addBay(bay);
    }

    /** Flat view of all bays (read-only) */
    public final List<Bay> getBays() {
        List<Bay> all = new ArrayList<>();
        aisles.values().stream()
                .sorted(Comparator.comparingInt(Aisle::getIndex))
                .forEach(a -> all.addAll(a.getBays()));
        return Collections.unmodifiableList(all);
    }

    public final Collection<Aisle> getAisles() {
        return Collections.unmodifiableCollection(aisles.values());
    }

    // Wagons
    public final void addWagon(Wagon wagon) {
        if (!boxIds.add(wagon.getBoxId()))
            throw new IllegalStateException("Duplicate boxId: " + wagon.getBoxId());
        wagons.add(wagon);
    }
    public final List<Wagon> getWagons() { return Collections.unmodifiableList(wagons); }

    // Orders / Returns
    public final void addOrder(Order order) { orders.put(order.getOrderId(), order); }
    public final Map<String, Order> getOrders() { return Collections.unmodifiableMap(orders); }
    public final void addReturn(ReturnItem r) { returns.add(r); }
    public final List<ReturnItem> getReturns() { return Collections.unmodifiableList(returns); }

    // Optional: configure Src.warehouse id if your CSV has it
    public final void setWarehouseId(String id) { this.warehouseId = id; }
    public final String getWarehouseId() { return warehouseId; }

    public final Wagon getWagonByBoxId(String boxId) {
        for (Wagon w : wagons) {
            if (w.getBoxId().equals(boxId)) return w;
        }
        return null;
    }

    public final void setWagonQuantity(String boxId, int newQty) {
        if (newQty < 0) {
            throw new IllegalArgumentException("newQty cannot be negative for boxId " + boxId);
        }
        for (int i = 0; i < wagons.size(); i++) {
            Wagon w = wagons.get(i);
            if (w.getBoxId().equals(boxId)) {
                wagons.set(i, new Wagon(
                        w.getWagonId(),
                        w.getBoxId(),
                        w.getSku(),
                        newQty,
                        w.getExpiryDate(),
                        w.getReceivedAt()
                ));
                return;
            }
        }
        throw new IllegalArgumentException("boxId not found: " + boxId);
    }


    /** Retorna a Bay que contém o boxId, ou null se não existir */
    public final Bay getBayByBoxId(String boxId) {
        for (Bay bay : getBays()) {
            if (bay.getBoxIds().contains(boxId)) return bay;
        }
        return null;
    }

    /** Retorna a Bay específica pelo warehouseId, aisleIndex e bayNumber, ou null se não existir */
    public final Bay getBay(String warehouseId, int aisleIndex, int bayNumber) {
        Aisle aisle = aisles.get(aisleIndex);
        if (aisle == null) return null;
        return aisle.getBay(bayNumber).orElse(null);
    }
}