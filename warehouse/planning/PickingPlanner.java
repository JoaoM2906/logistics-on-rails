package warehouse.planning;

import warehouse.model.Item;
import warehouse.model.Trolley;

import java.util.ArrayList;
import java.util.List;

public class PickingPlanner {

    // First Fit Heuristic
    public List<Trolley> firstFit(List<Item> items, List<Integer> quantities, double trolleyCapacity) {
        List<Trolley> trolleys = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Item item = items.get(i);
            int quantity = quantities.get(i);
            boolean itemPacked = false;
            ItemWithQuantity itemWithQuantity = new ItemWithQuantity(item, quantity); // Using ItemWithQuantity
            for (Trolley trolley : trolleys) {
                if (trolley.addItem(itemWithQuantity.getItem(), itemWithQuantity.getQuantity())) {
                    itemPacked = true;
                    break;
                }
            }
            if (!itemPacked) {
                Trolley newTrolley = new Trolley(trolleyCapacity);
                newTrolley.addItem(itemWithQuantity.getItem(), itemWithQuantity.getQuantity());
                trolleys.add(newTrolley);
            }
        }
        return trolleys;
    }

    // First Fit Decreasing Heuristic
    public List<Trolley> firstFitDecreasing(List<Item> items, List<Integer> quantities, double trolleyCapacity) {
        List<Trolley> trolleys = new ArrayList<>();
        List<ItemWithQuantity> itemWithQuantities = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            itemWithQuantities.add(new ItemWithQuantity(items.get(i), quantities.get(i)));
        }

        itemWithQuantities.sort((a, b) -> Double.compare(b.getTotalWeight(), a.getTotalWeight())); // Descending order

        for (ItemWithQuantity itemWithQuantity : itemWithQuantities) {
            boolean itemPacked = false;
            for (Trolley trolley : trolleys) {
                if (trolley.addItem(itemWithQuantity.getItem(), itemWithQuantity.getQuantity())) {
                    itemPacked = true;
                    break;
                }
            }
            if (!itemPacked) {
                Trolley newTrolley = new Trolley(trolleyCapacity);
                newTrolley.addItem(itemWithQuantity.getItem(), itemWithQuantity.getQuantity());
                trolleys.add(newTrolley);
            }
        }
        return trolleys;
    }


    // Best Fit Decreasing Heuristic
    public List<Trolley> bestFitDecreasing(List<Item> items, List<Integer> quantities, double trolleyCapacity) {
        List<Trolley> trolleys = new ArrayList<>();
        List<ItemWithQuantity> itemWithQuantities = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            itemWithQuantities.add(new ItemWithQuantity(items.get(i), quantities.get(i)));
        }

        itemWithQuantities.sort((a, b) -> Double.compare(b.getTotalWeight(), a.getTotalWeight())); // Descending order

        for (ItemWithQuantity itemWithQuantity : itemWithQuantities) {
            double minRemainingSpace = Double.MAX_VALUE;
            Trolley bestTrolley = null;

            for (Trolley trolley : trolleys) {
                double remainingSpace = trolley.getMaxCapacity() - trolley.getCurrentWeight();
                if (remainingSpace >= itemWithQuantity.getTotalWeight() && remainingSpace < minRemainingSpace) {
                    minRemainingSpace = remainingSpace;
                    bestTrolley = trolley;
                }
            }

            if (bestTrolley == null) {
                Trolley newTrolley = new Trolley(trolleyCapacity);
                newTrolley.addItem(itemWithQuantity.getItem(), itemWithQuantity.getQuantity());
                trolleys.add(newTrolley);
            } else {
                bestTrolley.addItem(itemWithQuantity.getItem(), itemWithQuantity.getQuantity());
            }
        }
        return trolleys;
    }

    // Method to display the picking plan
    public void printPickingPlan(List<Trolley> trolleys) {
        for (Trolley trolley : trolleys) {
            System.out.println("Trolley used " + trolley.getUsedCapacityPercentage() + "% capacity.");
            for (Item item : trolley.getItems()) {
                System.out.println("Order ID: " + "orderId" + ", Line: " + "lineNumber" + ", Aisle: " + "aisle" +
                        ", Bay: " + "bayNumber" + ", BoxID: " + "boxId" + ", SKU: " + item.getSku() + ", Quantity: " + "quantity");
            }
            for (String log : trolley.getLogs()) {
                System.out.println("Log: " + log);
            }
        }
    }
}
