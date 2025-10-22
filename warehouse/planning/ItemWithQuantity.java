package warehouse.planning;

import warehouse.model.Item;

public class ItemWithQuantity {
    private final Item item;
    private final int quantity;

    public ItemWithQuantity(Item item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public Item getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalWeight() {
        return item.getTotalWeight(quantity); // Calculates total weight based on quantity
    }

    @Override
    public String toString() {
        return "ItemWithQuantity{item=" + item.getSku() + ", quantity=" + quantity + "}";
    }
}
