package warehouse.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a wagon from wagons.csv.
 */
public final class Wagon {
    private final String wagonId;
    private final String boxId;
    private final String sku;
    private final int quantity;
    private final LocalDate expiryDate;
    private final Instant receivedAt;

    public Wagon(String wagonId, String boxId, String sku, int quantity, LocalDate expiryDate, Instant receivedAt) {
        this.wagonId = wagonId;
        this.boxId = boxId;
        this.sku = sku;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
        this.receivedAt = receivedAt;
    }

    public String getWagonId() { return wagonId; }
    public String getBoxId() { return boxId; }
    public String getSku() { return sku; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public Instant getReceivedAt() { return receivedAt; }
}