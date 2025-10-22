package warehouse.model;

import java.util.Objects;

/**
 * Represents an item from items.csv.
 */
public class Item {
    private final String sku;
    private final String name;
    private final String category;
    private final String unit;
    private final double volume;
    private final double unitWeight;

    public Item(String sku, String name, String category, String unit, double volume, double unitWeight) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.volume = volume;
        this.unitWeight = unitWeight;
    }

    // Getters
    public String getSku() { return sku; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getUnit() { return unit; }
    public double getVolume() { return volume; }
    public double getUnitWeight() { return unitWeight; }

    public double getTotalWeight(int quantity) {
        return this.unitWeight * quantity; // Total weight = unit weight * quantity
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Item item = (Item) o;
        return Objects.equals(sku, item.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return "Item[SKU=" + sku + ", weight=" + unitWeight + ", volume=" + volume + "]";
    }
}
