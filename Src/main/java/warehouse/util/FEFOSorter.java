package warehouse.util;

import warehouse.Domain.Bay;
import warehouse.Domain.Wagon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Class responsible for sorting boxes inside a bay following FEFO (First Expired First Out).
 */
class FEFOSorter {

    /**
     * Sorts boxes in a bay according to FEFO.
     *
     * @param bay  bay to sort
     * @param data warehouse data
     */
    public void sortBayFEFO(Bay bay, WarehouseData data) {
        List<String> boxes = new ArrayList<>(bay.getBoxIds());
        Collections.sort(boxes, new Comparator<String>() {
            @Override
            public int compare(String id1, String id2) {
                Wagon w1 = data.getWagonByBoxId(id1);
                Wagon w2 = data.getWagonByBoxId(id2);
                if (w1 == null || w2 == null) return 0;

                if (w1.getExpiryDate() != null || w2.getExpiryDate() != null) {
                    if (w1.getExpiryDate() == null) return 1;
                    if (w2.getExpiryDate() == null) return -1;
                    int cmp = w1.getExpiryDate().compareTo(w2.getExpiryDate());
                    if (cmp != 0) return cmp;
                }

                if (w1.getReceivedAt() != null || w2.getReceivedAt() != null) {
                    if (w1.getReceivedAt() == null) return 1;
                    if (w2.getReceivedAt() == null) return -1;
                    int cmp = w1.getReceivedAt().compareTo(w2.getReceivedAt());
                    if (cmp != 0) return cmp;
                }

                return w1.getBoxId().compareTo(w2.getBoxId());
            }
        });
        bay.setBoxIds(boxes);
    }
}
