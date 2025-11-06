package warehouse.util;

import warehouse.Domain.Bay;
import warehouse.Domain.Wagon;

/**
 * Class responsible for relocating boxes between bays while maintaining FEFO order.
 */
class Relocator {

    /**
     * Moves a box to a new bay.
     *
     * @param boxId        ID of the box to move
     * @param newAisleIndex index of the new aisle
     * @param newBayNumber  number of the new bay
     * @param data         warehouse data
     * @param sorter       FEFO sorter
     * @return true if relocation was successful
     */
    public boolean relocateBox(String boxId, int newAisleIndex, int newBayNumber,
                               WarehouseData data, FEFOSorter sorter) {
        Wagon wagon = data.getWagonByBoxId(boxId);
        Bay oldBay = data.getBayByBoxId(boxId);
        if (wagon == null || oldBay == null) return false;

        oldBay.removeBoxId(boxId);

        Bay newBay = data.getBay(data.getWarehouseId(), newAisleIndex, newBayNumber);
        if (newBay == null) return false;

        newBay.addBoxId(boxId);
        sorter.sortBayFEFO(newBay, data);

        if (newBay.getSku() == null || newBay.getSku().isEmpty()) {
            newBay.setSku(wagon.getSku());
        }

        return true;
    }
}
