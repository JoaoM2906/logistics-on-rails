package warehouse.planning.model;

public class PickingLine {
    private final String orderId;
    private final int lineNo;
    private final String sku;
    private final int qty;
    private final String boxId;
    private final int aisle;
    private final int bay;
    private final double unitWeightKg;
    private final double totalWeightKg;

    public PickingLine(String orderId, int lineNo, String sku, int qty,
                       String boxId, int aisle, int bay, double unitWeightKg) {
        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.qty = qty;
        this.boxId = boxId;
        this.aisle = aisle;
        this.bay = bay;
        this.unitWeightKg = unitWeightKg;
        this.totalWeightKg = qty * unitWeightKg;
    }

    public String getOrderId() { return orderId; }
    public int getLineNo() { return lineNo; }
    public String getSku() { return sku; }
    public int getQty() { return qty; }
    public String getBoxId() { return boxId; }
    public int getAisle() { return aisle; }
    public int getBay() { return bay; }
    public double getUnitWeightKg() { return unitWeightKg; }
    public double getTotalWeightKg() { return totalWeightKg; }

    @Override
    public String toString() {
        return "PickingLine{" +
                "orderId='" + orderId + '\'' +
                ", lineNo=" + lineNo +
                ", sku='" + sku + '\'' +
                ", qty=" + qty +
                ", boxId='" + boxId + '\'' +
                ", aisle=" + aisle +
                ", bay=" + bay +
                ", unitWeightKg=" + unitWeightKg +
                ", totalWeightKg=" + totalWeightKg +
                '}';
    }
}
