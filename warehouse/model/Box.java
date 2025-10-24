package warehouse.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a Box stored in the warehouse.
 */
public class Box {
    private final String boxId;
    private final String sku;
    private final int quantity;
    private final Instant receivedAt;
    private final LocalDate expiryDate;

    public Box(String boxId, String sku, int quantity, Instant receivedAt, LocalDate expiryDate) {
        this.boxId = boxId;
        this.sku = sku;
        this.quantity = quantity;
        this.receivedAt = receivedAt;
        this.expiryDate = expiryDate;
    }

    public String getBoxId() {
        return boxId;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    @Override
    public String toString() {
        return "Box{" +
                "boxId='" + boxId + '\'' +
                ", sku='" + sku + '\'' +
                ", quantity=" + quantity +
                ", receivedAt=" + receivedAt +
                ", expiryDate=" + expiryDate +
                '}';
    }
}
