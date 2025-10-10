package warehouse.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a return item from returns.csv.
 */
public final class ReturnItem {
    private final String returnId;
    private final String sku;
    private final int quantity;
    private final String reason;
    private final Instant timestamp;
    private final LocalDate expiryDate;

    public ReturnItem(String returnId, String sku, int quantity, String reason, Instant timestamp, LocalDate expiryDate) {
        this.returnId = returnId;
        this.sku = sku;
        this.quantity = quantity;
        this.reason = reason;
        this.timestamp = timestamp;
        this.expiryDate = expiryDate;
    }

    public String getReturnId() { return returnId; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public String getReason() { return reason; }
    public Instant getTimestamp() { return timestamp; }
    public LocalDate getExpiryDate() { return expiryDate; }
}