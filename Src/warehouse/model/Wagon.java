package Src.warehouse.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a wagon from wagons.csv.
 */
public class Wagon {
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

    public final String getWagonId() { return wagonId; }
    public final String getBoxId() { return boxId; }
    public final String getSku() { return sku; }
    public final int getQuantity() { return quantity; }
    public final LocalDate getExpiryDate() { return expiryDate; }
    public final Instant getReceivedAt() { return receivedAt; }

    @Override
    public String toString() {
        return "Wagon{" +
                "wagonId='" + wagonId + '\'' +
                ", boxId='" + boxId + '\'' +
                ", sku='" + sku + '\'' +
                ", quantity=" + quantity +
                ", expiryDate=" + expiryDate +
                ", receivedAt=" + receivedAt +
                '}';
    }
}