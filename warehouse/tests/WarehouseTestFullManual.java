package warehouse.tests;

import warehouse.model.*;
import warehouse.util.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class WarehouseTestFullManual {
    public static void main(String[] args) {
        WarehouseData data = WarehouseDataHolder.getInstance().getData();
        data.clear();

        // Definir o ID do armazém
        data.setWarehouseId("WH1");

        // Adicionar SKUs
        data.addItem(new Item("SKU1", "Milk", "Dairy", "L", 1.0, 1.0));
        data.addItem(new Item("SKU2", "Cereal", "Food", "Box", 2.0, 0.5));
        data.addItem(new Item("SKU3", "Juice", "Beverage", "L", 1.0, 1.0));

        // Criar baias
        data.addBay(new Bay("WH1", 1, 1, 2));
        data.addBay(new Bay("WH1", 1, 2, 2));
        data.addBay(new Bay("WH1", 2, 1, 1)); // menor capacidade

        // Adicionar wagons para unload (FEFO/FIFO)
        data.addWagon(new Wagon("W1", "B001", "SKU1", 10, LocalDate.of(2025, 12, 1), Instant.parse("2025-10-10T10:00:00Z")));
        data.addWagon(new Wagon("W2", "B002", "SKU1", 5,  LocalDate.of(2025, 11, 1), Instant.parse("2025-10-09T10:00:00Z")));
        data.addWagon(new Wagon("W3", "B003", "SKU2", 7,  LocalDate.of(2025, 10, 1), Instant.parse("2025-10-08T10:00:00Z")));
        data.addWagon(new Wagon("W4", "B004", "SKU2", 3,  LocalDate.of(2025, 12, 5), Instant.parse("2025-10-07T10:00:00Z")));
        data.addWagon(new Wagon("W5", "B005", "SKU1", 5,  LocalDate.of(2025, 11, 15), Instant.parse("2025-10-06T10:00:00Z")));
        data.addWagon(new Wagon("W6", "B006", "SKU3", 4,  null,                         Instant.parse("2025-10-05T10:00:00Z"))); // SKU3 sem expiry

        // Wagon com SKU desconhecido
        data.addWagon(new Wagon("W7", "B007", "SKU_UNKNOWN", 2, null, Instant.now()));

        WarehouseOperations ops = new WarehouseOperations();

        // ===== UNLOAD =====
        System.out.println("=== UNLOAD ===");
        ops.unloadWagons();
        printBays(data);

        // ===== DISPATCH =====
        System.out.println("\n=== DISPATCH ===");
        List<String> dispatchedSku1 = ops.dispatch("SKU1", 3); // deveria retirar os FEFO corretos
        System.out.println("Boxes despachadas SKU1: " + dispatchedSku1);
        printBays(data);

        // Tentar despachar mais do que stock
        List<String> dispatchedSku2 = ops.dispatch("SKU2", 10);
        System.out.println("Boxes despachadas SKU2: " + dispatchedSku2);
        printBays(data);

        // ===== RELOCATE =====
        System.out.println("\n=== RELOCATE ===");
        // Pegar um box SKU3 e mover para baia (1,1)
        boolean relocated = ops.relocateBox("B006", 1, 1);
        System.out.println("Relocated B006: " + relocated);
        printBays(data);

        // Tentar mover um box inexistente
        boolean relocatedFail = ops.relocateBox("B999", 1, 1);
        System.out.println("Relocated B999 (deve falhar): " + relocatedFail);
    }

    private static void printBays(WarehouseData data) {
        for (Bay bay : data.getBays()) {
            System.out.println("Baia " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): " +
                    bay.getBoxIds() + " [SKU=" + bay.getSku() + "]");
        }
    }
}
