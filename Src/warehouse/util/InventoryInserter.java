package Src.warehouse.util;

import Src.warehouse.model.Box;

/**
 * Adapter interface to insert a Box into the inventory.
 */
public interface InventoryInserter {
    void insertBox(Box box) throws Exception;
}
