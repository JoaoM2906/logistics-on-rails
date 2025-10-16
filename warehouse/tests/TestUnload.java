package warehouse.tests;

import warehouse.model.*;
import warehouse.util.*;

import java.time.Instant;
import java.time.LocalDate;

public class TestUnload {
    public static void main(String[] args) {
        WarehouseData data = WarehouseDataHolder.getInstance().getData();
        data.clear();

        // Set warehouse id to match the bays you’ll add
        data.setWarehouseId("WH1");

        // Adicionar items
        data.addItem(new Item("SKU1", "Milk", "Dairy", "L", 1.0, 1.0));
        data.addItem(new Item("SKU2", "Cereal", "Food", "Box", 2.0, 0.5));

        // Criar baias
        data.addBay(new Bay("WH1", 1, 1, 3));
        data.addBay(new Bay("WH1", 1, 2, 3));

        // Criar wagons (corrigir W3 e ids únicos)
        // Wagon(String wagonId, String boxId, String sku, int units, LocalDate expiryDate, Instant receivedAt)
        data.addWagon(new Wagon("W1", "B001", "SKU1", 10, LocalDate.of(2025, 10, 20), Instant.parse("2025-10-16T10:00:00Z")));
        data.addWagon(new Wagon("W2", "B002", "SKU1", 5,  LocalDate.of(2025, 10, 18), Instant.parse("2025-10-16T09:00:00Z")));
        data.addWagon(new Wagon("W3", "B005", "SKU2", 8,  null,                         Instant.parse("2025-10-16T08:00:00Z"))); // <- fixed
        data.addWagon(new Wagon("W4", "B004", "SKU1", 7,  LocalDate.of(2025, 10, 18), Instant.parse("2025-10-16T07:00:00Z")));
        data.addWagon(new Wagon("W5", "B003", "SKU1", 7,  LocalDate.of(2025, 10, 18), Instant.parse("2025-10-16T08:00:00Z"))); // <- id unique

        // Chamar unload
        WarehouseOperations ops = new WarehouseOperations();
        ops.unloadWagons();

        // Mostrar estado das baias
        System.out.println("Estado das baias após unload:");
        for (Bay bay : data.getBays()) {
            System.out.println("Baia " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): " + bay.getBoxIds()
                    + " [SKU=" + bay.getSku() + "]");
        }
    }
}
