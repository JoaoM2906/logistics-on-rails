package Src.warehouse.planning;

public class AllocationRow {
    public final String orderId;
    public final int lineNo;
    public final String sku;
    public final int qty;
    public final String boxId;
    public final String warehouseId;
    public final int aisleIndex;
    public final int bayNumber;

    public AllocationRow(String orderId, int lineNo, String sku, int qty, String boxId,
                         String warehouseId, int aisleIndex, int bayNumber) {
        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.qty = qty;
        this.boxId = boxId;
        this.warehouseId = warehouseId;
        this.aisleIndex = aisleIndex;
        this.bayNumber = bayNumber;
    }

    @Override public final String toString() {
        return String.format("%s line %d sku %s -> qty %d from box %s [%s/%d/%d]",
                orderId, lineNo, sku, qty, boxId, warehouseId, aisleIndex, bayNumber);
    }
}
