package Src.warehouse.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a return item from returns.csv.
 */
public class ReturnItem {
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

    public final String getReturnId() { return returnId; }
    public final String getSku() { return sku; }
    public final int getQuantity() { return quantity; }
    public final String getReason() { return reason; }
    public final Instant getTimestamp() { return timestamp; }
    public final LocalDate getExpiryDate() { return expiryDate; }
}