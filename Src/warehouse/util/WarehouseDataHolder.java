package Src.warehouse.util;

import java.util.Collections;
import java.util.List;

/**
 * Singleton to provide access to WarehouseData.
 */
public  class WarehouseDataHolder {
    private static final WarehouseDataHolder INSTANCE = new WarehouseDataHolder();
    private final WarehouseData data = new WarehouseData();

    private WarehouseDataHolder() {}

    public static WarehouseDataHolder getInstance() {
        return INSTANCE;
    }

    public final WarehouseData getData() {
        return data;
    }

    public final List<String> getErrors() {
        return Collections.emptyList(); // Errors handled by importers
    }
}