package warehouse.util;

import warehouse.Domain.Bay;
import warehouse.Domain.Wagon;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Class responsible for dispatching boxes according to the requested quantity, following FEFO.
 */
class Dispatcher {

    /**
     * Dispatches boxes of a specific SKU.
     *
     * @param sku      SKU to dispatch
     * @param quantity desired quantity
     * @param data     warehouse data
     * @return list of boxIds that were dispatched
     */
    public List<String> dispatch(String sku, int quantity, WarehouseData data) {
        List<String> dispatched = new ArrayList<>();
        int remaining = quantity;

        for (Bay bay : data.getBays()) {
            if (!sku.equals(bay.getSku())) continue;

            List<String> boxes = new ArrayList<>(bay.getBoxIds());
            Iterator<String> it = boxes.iterator();
            while (remaining > 0 && it.hasNext()) {
                String boxId = it.next();
                Wagon w = data.getWagonByBoxId(boxId);
                if (w == null) continue;

                int take = Math.min(remaining, w.getQuantity());
                if (take <= 0) continue;

                dispatched.add(boxId);
                remaining -= take;
                data.setWagonQuantity(boxId, w.getQuantity() - take);

                if (w.getQuantity() - take == 0) it.remove();
            }
            bay.setBoxIds(boxes);
            if (remaining == 0) break;
        }

        return dispatched;
    }
}
