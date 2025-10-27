package Src.warehouse.planning;

import java.time.Instant;
import java.time.LocalDate;
import Src.warehouse.model.Box;
import Src.warehouse.model.ReturnItem;
import Src.warehouse.util.InventoryInserter;

/**
 * Creates a Box for a restocked return (boxId = "RET-" + returnId) and delegates insertion.
 */
public class RestockService {
    private final InventoryInserter inserter;

    public RestockService(InventoryInserter inserter) {
        this.inserter = inserter;
    }

    /**
     * Restock given quantity from a ReturnItem.
     * @param r return item (existing class in your project)
     * @param qtyToRestock quantity to insert as a new box
     * @throws Exception if inserter fails
     */
    public final void restock(ReturnItem r, int qtyToRestock) throws Exception {
        String boxId = "RET-" + r.getReturnId();
        Instant now = Instant.now();
        LocalDate expiry = r.getExpiryDate();
        Box box = new Box(boxId, r.getSku(), qtyToRestock, now, expiry);
        inserter.insertBox(box);
    }
}
