package Src.warehouse.planning.model;

public class PickingLine {
    private final String orderId;
    private final int lineNo;
    private final String sku;
    private final int qty;
    private final String boxId;
    private final int aisle;
    private final int bay;
    private final double weightKg;

    public PickingLine(String orderId, int lineNo, String sku, int qty,
                       String boxId, int aisle, int bay, double unitWeightKg) {
        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.qty = qty;
        this.boxId = boxId;
        this.aisle = aisle;
        this.bay = bay;
        this.weightKg = qty * unitWeightKg;
    }

    public final String getOrderId() { return orderId; }
    public final int getLineNo() { return lineNo; }
    public final String getSku() { return sku; }
    public final int getQty() { return qty; }
    public final String getBoxId() { return boxId; }
    public final int getAisle() { return aisle; }
    public final int getBay() { return bay; }
    public final double getWeightKg() { return weightKg; }
}
