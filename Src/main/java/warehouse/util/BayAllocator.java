package warehouse.util;

import warehouse.Domain.Bay;

import java.util.ArrayList;
import java.util.List;

/**
 * Class responsible for allocating boxes into appropriate bays.
 * Chooses existing bays with free space or empty bays if needed.
 */
class BayAllocator {

    /**
     * Finds the most suitable bay for a given SKU.
     *
     * @param sku  SKU to allocate
     * @param data warehouse data
     * @return selected bay, or null if no bay is available
     */
    public Bay findBayForSku(String sku, WarehouseData data) {
        List<Bay> candidateBays = new ArrayList<>();
        for (Bay bay : data.getBays()) {
            if (sku.equals(bay.getSku()) && bay.getBoxIds().size() < bay.getCapacityBoxes()) {
                candidateBays.add(bay);
            }
        }

        if (!candidateBays.isEmpty()) {
            return selectBestBay(candidateBays);
        }

        // Search for empty bay
        for (Bay bay : data.getBays()) {
            if (bay.getSku() == null || bay.getSku().isEmpty()) {
                bay.setSku(sku);
                return bay;
            }
        }

        return null; // no bay available
    }

    /**
     * Selects the best bay based on free space, aisle, and bay number.
     */
    private Bay selectBestBay(List<Bay> bays) {
        Bay best = null;
        for (Bay b : bays) {
            if (best == null || compareBays(b, best) < 0) {
                best = b;
            }
        }
        return best;
    }

    private int compareBays(Bay b1, Bay b2) {
        int free1 = b1.getCapacityBoxes() - b1.getBoxIds().size();
        int free2 = b2.getCapacityBoxes() - b2.getBoxIds().size();
        if (free1 != free2) return free2 - free1; // most free space first
        if (b1.getAisleIndex() != b2.getAisleIndex()) return b1.getAisleIndex() - b2.getAisleIndex();
        return b1.getBayNumber() - b2.getBayNumber();
    }
}
