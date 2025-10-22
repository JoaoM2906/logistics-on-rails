package warehouse.model;

import java.util.ArrayList;
import java.util.List;

public class Trolley {
    private double maxCapacity; // Maximum Trolley capacity
    private double currentWeight; // Current weight in Trolley
    private List<Item> items; // List of items allocated to the Trolley
    private List<String> logs; // Partial or deferred allocation logs

    public Trolley(double maxCapacity) {
        this.maxCapacity = maxCapacity;
        this.currentWeight = 0;
        this.items = new ArrayList<>();
        this.logs = new ArrayList<>();
    }

    // Method to add item to Trolley, considering quantity and handling splitting or postponement
    public boolean addItem(Item item, int quantity) {
        double totalWeight = item.getTotalWeight(quantity); // Calculates total weight based on quantity
        if (this.currentWeight + totalWeight <= maxCapacity) {
            items.add(item);
            currentWeight += totalWeight;
            return true;
        }
        if (this.currentWeight < maxCapacity) {
            // Split the item
            int remainingQuantity = quantity - (int)((maxCapacity - currentWeight) / item.getUnitWeight());
            items.add(item);
            currentWeight += item.getTotalWeight(quantity - remainingQuantity);
            logs.add("Partial allocation: SKU " + item.getSku() + ", quantity " + remainingQuantity);
            return true;
        } else {
            logs.add("Skipped due to capacity: SKU " + item.getSku() + ", quantity " + quantity);
            return false;
        }
    }

    // Getters
    public double getUsedCapacityPercentage() {
        return (currentWeight / maxCapacity) * 100;
    }

    public List<Item> getItems() {
        return items;
    }

    public double getCurrentWeight() {
        return currentWeight;
    }

    public double getMaxCapacity() {
        return maxCapacity;
    }

    public List<String> getLogs() {
        return logs;
    }
}
