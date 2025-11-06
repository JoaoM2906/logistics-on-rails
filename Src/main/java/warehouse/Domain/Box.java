package warehouse.Domain;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a Box stored in the Src.main.warehouse.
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

    public final String getBoxId() {
        return boxId;
    }

    public final String getSku() {
        return sku;
    }

    public final int getQuantity() {
        return quantity;
    }




    @Override
    public final String toString() {
        return "Box{" +
                "boxId='" + boxId + '\'' +
                ", sku='" + sku + '\'' +
                ", quantity=" + quantity +
                ", receivedAt=" + receivedAt +
                ", expiryDate=" + expiryDate +
                '}';
    }
}
