package warehouse.Domain;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a returned item in the warehouse.
 */
public class ReturnItem {
    private final String returnId;
    private final String sku;
    private final int quantity;
    private final String reason;
    private final Instant timestamp;
    private final LocalDate expiryDate;

    /**
     * Constructs a new ReturnItem.
     *
     * @param returnId    the return ID
     * @param sku         the stock keeping unit
     * @param quantity    the quantity returned
     * @param reason      the reason for return
     * @param timestamp   the timestamp of the return
     * @param expiryDate  the expiry date, if applicable
     */
    public ReturnItem(String returnId, String sku, int quantity, String reason, Instant timestamp, LocalDate expiryDate) {
        this.returnId = returnId;
        this.sku = sku;
        this.quantity = quantity;
        this.reason = reason;
        this.timestamp = timestamp;
        this.expiryDate = expiryDate;
    }

    public String getReturnId() {
        return returnId;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }
}