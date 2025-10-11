package warehouse.util;

import warehouse.model.*;

import java.util.*;

/**
 * Manages in-memory warehouse data.
 */
public final class WarehouseData {
    private final Map<String, Item> items = new HashMap<>();
    private final Set<String> knownSkus = new HashSet<>();
    private final List<Bay> bays = new ArrayList<>();
    private final List<Wagon> wagons = new ArrayList<>();
    private final Map<String, Order> orders = new HashMap<>();
    private final List<ReturnItem> returns = new ArrayList<>();
    private final Set<String> boxIds = new HashSet<>(); // Track unique boxIds

    public void clear() {
        items.clear();
        knownSkus.clear();
        bays.clear();
        wagons.clear();
        orders.clear();
        returns.clear();
        boxIds.clear();
    }

    public void addItem(Item item) {
        items.put(item.getSku(), item);
        knownSkus.add(item.getSku());
    }

    public void addBay(Bay bay) {
        bays.add(bay);
    }

    public void addWagon(Wagon wagon) {
        if (!boxIds.add(wagon.getBoxId())) {
            throw new IllegalStateException("Duplicate boxId: " + wagon.getBoxId());
        }
        wagons.add(wagon);
    }

    public void addOrder(Order order) {
        orders.put(order.getOrderId(), order);
    }

    public void addReturn(ReturnItem returnItem) {
        returns.add(returnItem);
    }

    public boolean isKnownSku(String sku) {
        return knownSkus.contains(sku);
    }

    public boolean isUniqueBoxId(String boxId) {
        return boxIds.add(boxId); // add returns false if already present
    }

    // Getters with unmodifiable views
    public Map<String, Item> getItems() { return Collections.unmodifiableMap(items); }
    public List<Bay> getBays() { return Collections.unmodifiableList(bays); }
    public List<Wagon> getWagons() { return Collections.unmodifiableList(wagons); }
    public Map<String, Order> getOrders() { return Collections.unmodifiableMap(orders); }
    public List<ReturnItem> getReturns() { return Collections.unmodifiableList(returns); }
}