package warehouse.model;

/**
 * Represents an order line from order_lines.csv.
 */
public final class OrderLine {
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

    public String getOrderId() { return orderId; }
    public int getLineNo() { return lineNo; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
}