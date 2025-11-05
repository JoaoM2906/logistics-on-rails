package warehouse.util;

import warehouse.Domain.Box;

/**
 * Adapter interface to insert a Box into the inventory.
 */
public interface InventoryInserter {
    void insertBox(Box box) throws Exception;
}
