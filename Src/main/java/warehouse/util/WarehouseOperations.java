package warehouse.util;

import warehouse.Domain.Bay;
import warehouse.Domain.Wagon;

import java.util.*;

/**
 * Class that coordinates the main warehouse operations:
 * unloading wagons, dispatching boxes, and relocating boxes.
 * Maintains FEFO order of boxes and uses helper classes for modularity.
 */
public class WarehouseOperations {

    private final WarehouseData data = WarehouseDataHolder.getInstance().getData();
    private final BayAllocator allocator = new BayAllocator();
    private final FEFOSorter fefoSorter = new FEFOSorter();
    private final Dispatcher dispatcher = new Dispatcher();
    private final Relocator relocator = new Relocator();

    /**
     * Unloads all wagons in the warehouse.
     * For each wagon:
     *  - Checks if the SKU is known
     *  - Allocates the box in an appropriate bay
     *  - Records errors if no bay is available or if the bay is full
     * Finally, sorts all bays using FEFO.
     *
     * @return a list of error messages occurred during unloading
     */
    public List<String> unloadWagons() {
        List<String> errors = new ArrayList<>();
        List<Wagon> wagons = data.getWagons();

        for (Wagon wagon : wagons) {
            Bay bay = allocator.findBayForSku(wagon.getSku(), data);
            if (bay == null) {
                errors.add("No bay available for box " + wagon.getBoxId() + " (SKU: " + wagon.getSku() + ")");
                continue;
            }

            boolean added = bay.addBoxId(wagon.getBoxId());
            if (!added) {
                errors.add("Bay full for box " + wagon.getBoxId());
            }
        }

        // Sort all bays by FEFO
        for (Bay bay : data.getBays()) {
            fefoSorter.sortBayFEFO(bay, data);
        }

        return errors;
    }

    /**
     * Dispatches boxes of a specific SKU.
     * Uses FEFO to select boxes for dispatch.
     *
     * @param sku      SKU to dispatch
     * @param quantity desired quantity
     * @return list of boxIds that were dispatched
     */
    public List<String> dispatch(String sku, int quantity) {
        return dispatcher.dispatch(sku, quantity, data);
    }

    /**
     * Relocates a box to a new bay.
     * Maintains FEFO order in the new bay.
     *
     * @param boxId        ID of the box to move
     * @param newAisleIndex index of the new aisle
     * @param newBayNumber  number of the new bay
     * @return true if the relocation was successful, false otherwise
     */
    public boolean relocateBox(String boxId, int newAisleIndex, int newBayNumber) {
        return relocator.relocateBox(boxId, newAisleIndex, newBayNumber, data, fefoSorter);
    }
}
