package Src.warehouse.model;

/**
 * Represents an order line from order_lines.csv.
 */
public class OrderLine {
    private final String orderId;
    private final int lineNo;
    private final String sku;
    private final int quantity;

    public OrderLine(String orderId, int lineNo, String sku, int quantity) {
        this.orderId = orderId;
        this.lineNo = lineNo;
        this.sku = sku;
        this.quantity = quantity;
    }

    public final String getOrderId() { return orderId; }
    public final int getLineNo() { return lineNo; }
    public final String getSku() { return sku; }
    public final int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return "OrderLine{" +
                "orderId='" + orderId + '\'' +
                ", lineNo=" + lineNo +
                ", sku='" + sku + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}