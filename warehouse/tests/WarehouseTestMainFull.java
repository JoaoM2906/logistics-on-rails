package warehouse.tests;

import warehouse.model.Bay;
import warehouse.model.Wagon;
import warehouse.util.WarehouseDataHolder;
import warehouse.util.WarehouseOperations;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;

public class WarehouseTestMainFull {

    public static void main(String[] args) {
        var data = WarehouseDataHolder.getInstance().getData();
        data.clear();

        // Ensure warehouseId matches the bays
        data.setWarehouseId("WH1");

        // Criar baias
        data.addBay(new Bay("WH1", 1, 1, 2));
        data.addBay(new Bay("WH1", 1, 2, 2));

        // Criar SKUs conhecidos
        data.addItem(new warehouse.model.Item("SKU1", "Item1", "Cat1", "unit", 1.0, 1.0));
        data.addItem(new warehouse.model.Item("SKU2", "Item2", "Cat1", "unit", 1.0, 1.0));

        // Wagons para testar FIFO + FEFO
        data.addWagon(new Wagon("W1", "B001", "SKU1", 10, LocalDate.of(2025, Month.DECEMBER, 1), Instant.parse("2025-10-10T10:00:00Z")));
        data.addWagon(new Wagon("W2", "B002", "SKU1", 5,  LocalDate.of(2025, Month.NOVEMBER, 1),  Instant.parse("2025-10-09T10:00:00Z")));
        data.addWagon(new Wagon("W3", "B003", "SKU2", 7,  LocalDate.of(2025, Month.OCTOBER, 1),   Instant.parse("2025-10-08T10:00:00Z")));
        data.addWagon(new Wagon("W4", "B004", "SKU2", 3,  LocalDate.of(2025, Month.DECEMBER, 5),  Instant.parse("2025-10-07T10:00:00Z")));

        // Wagon com SKU desconhecido (deve logar erro e ser ignorado)
        data.addWagon(new Wagon("W5", "B005", "SKU_UNKNOWN", 5, null, Instant.now()));

        // Wagon extra para testar baia cheia
        data.addWagon(new Wagon("W6", "B006", "SKU1", 5,  LocalDate.of(2025, Month.NOVEMBER, 15), Instant.parse("2025-10-06T10:00:00Z")));

        // Executar unload
        WarehouseOperations ops = new WarehouseOperations();
        ops.unloadWagons();

        // Mostrar estado final das baias
        System.out.println("\n=== Estado das baias após unload ===");
        for (Bay bay : data.getBays()) {
            System.out.println("Baia " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): " + bay.getBoxIds()
                    + " [SKU=" + bay.getSku() + "]");
        }
    }
}
