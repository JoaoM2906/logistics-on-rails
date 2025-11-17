package warehouse.util;

import warehouse.Infrastructure.DataHolder;

/**
 * Singleton to provide access to WarehouseData.
 */
public class WarehouseDataHolder {
    private static final WarehouseDataHolder INSTANCE = new WarehouseDataHolder();
    private final WarehouseData data;

    private WarehouseDataHolder() {
        this.data = new WarehouseData(new DataHolder());
    }

    public static WarehouseDataHolder getInstance() {
        return INSTANCE;
    }

    public  final WarehouseData getData() {
        return data;
    }
}