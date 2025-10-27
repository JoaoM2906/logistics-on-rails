package Src.warehouse.model;


/**

 Represents an item from items.csv.*/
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

    public final String getSku() { return sku; }
    public final String getName() { return name; }
    public final String getCategory() { return category; }
    public final String getUnit() { return unit; }
    public final double getVolume() { return volume; }
    public final double getUnitWeight() { return unitWeight; }

    @Override
    public String toString() {
        return "Item{" +
                "sku='" + sku + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", unit='" + unit + '\'' +
                ", volume=" + volume +
                ", unitWeight=" + unitWeight +
                '}';
    }
}
