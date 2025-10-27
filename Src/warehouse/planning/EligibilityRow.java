package Src.warehouse.planning;

public class EligibilityRow {
    public final String orderId;
    public final int lineNo;
    public final String sku;
    public final int requestedQty;
    public final int allocatedQty;
    public final EligibilityStatus status;

    public EligibilityRow(String orderId, int lineNo, String sku,
                          int requestedQty, int allocatedQty, EligibilityStatus status) {
        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.requestedQty = requestedQty;
        this.allocatedQty = allocatedQty;
        this.status = status;
    }

    @Override public final String toString() {
        return String.format("%s line %d sku %s: requested=%d allocated=%d status=%s",
                orderId, lineNo, sku, requestedQty, allocatedQty, status);
    }
}
