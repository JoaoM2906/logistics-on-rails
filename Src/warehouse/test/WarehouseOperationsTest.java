package Src.warehouse.test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import Src.warehouse.model.Bay;
import Src.warehouse.model.Wagon;
import Src.warehouse.model.Item;
import Src.warehouse.util.WarehouseData;
import Src.warehouse.util.WarehouseDataHolder;
import Src.warehouse.util.WarehouseOperations;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WarehouseOperationsTest {

    private WarehouseOperations operations;
    private WarehouseData data;

    @BeforeEach
    final void setUp() {
        data = WarehouseDataHolder.getInstance().getData();
        data.clear();
        operations = new WarehouseOperations();
    }

    @Test
    final void testUnloadWagons_withKnownSkuAndAvailableBay() {
        // Arrange
        Bay bay = new Bay(data.getWarehouseId(), 0, 1, 3);
        data.addBay(bay);
        data.addItem(new Item("SKU1", "Produto Teste", "Categoria A", "Unidade", 1.0, 0.5));

        Wagon wagon = new Wagon("W1", "BOX1", "SKU1", 10,
                LocalDate.now().plusDays(10), Instant.now().minus(2, ChronoUnit.DAYS));
        data.addWagon(wagon);

        // Act
        operations.unloadWagons();

        // Assert
        assertEquals("SKU1", bay.getSku());
        assertTrue(bay.getBoxIds().contains("BOX1"));
    }

    @Test
    final void testUnloadWagons_withUnknownSku() {
        Bay bay = new Bay(data.getWarehouseId(), 0, 1, 2);
        data.addBay(bay);

        Wagon wagon = new Wagon("W2", "BOX2", "UNKNOWN", 5, null, Instant.now());
        data.addWagon(wagon);

        operations.unloadWagons();

        assertTrue(bay.getBoxIds().isEmpty(), "Bay deve continuar vazia com SKU desconhecido");
    }

    @Test
    final void testUnloadWagons_noAvailableBay() {
        Bay bay = new Bay(data.getWarehouseId(), 0, 1, 1);
        bay.setSku("OUTRO");
        bay.addBoxId("CHEIO");
        data.addBay(bay);
        data.addItem(new Item("SKU1", "Produto Teste", "Categoria A", "Unidade", 1.0, 0.5));

        Wagon wagon = new Wagon("W3", "BOX3", "SKU1", 5, null, Instant.now());
        data.addWagon(wagon);

        operations.unloadWagons();

        assertFalse(bay.getBoxIds().contains("BOX3"));
    }

    @Test
    final void testDispatch_removesBoxesAndUpdatesQuantities() {
        // Arrange
        Bay bay = new Bay(data.getWarehouseId(), 0, 1, 3);
        bay.setSku("SKU1");
        bay.addBoxId("BOX1");
        bay.addBoxId("BOX2");
        data.addBay(bay);
        data.addItem(new Item("SKU1", "Produto Teste", "Categoria A", "Unidade", 1.0, 0.5));

        Wagon w1 = new Wagon("W1", "BOX1", "SKU1", 5,
                LocalDate.now().plusDays(5), Instant.now().minus(2, ChronoUnit.DAYS));
        Wagon w2 = new Wagon("W2", "BOX2", "SKU1", 3,
                LocalDate.now().plusDays(7), Instant.now().minus(2, ChronoUnit.DAYS));
        data.addWagon(w1);
        data.addWagon(w2);

        // Act
        List<String> dispatched = operations.dispatch("SKU1", 6);

        // Assert
        assertEquals(List.of("BOX1", "BOX2"), dispatched);
        assertEquals(0, data.getWagonByBoxId("BOX1").getQuantity());
        assertEquals(2, data.getWagonByBoxId("BOX2").getQuantity());
        assertFalse(bay.getBoxIds().contains("BOX1"));
        assertTrue(bay.getBoxIds().contains("BOX2"));
    }

    @Test
    final void testDispatch_withInsufficientStock() {
        Bay bay = new Bay(data.getWarehouseId(), 0, 1, 1);
        bay.setSku("SKU2");
        bay.addBoxId("BOX5");
        data.addBay(bay);
        data.addItem(new Item("SKU2", "Produto 2", "Categoria B", "Caixa", 0.8, 0.3));

        Wagon w = new Wagon("W3", "BOX5", "SKU2", 2, null, Instant.now());
        data.addWagon(w);

        List<String> dispatched = operations.dispatch("SKU2", 5);

        // Se o método apenas despachar o que existe
        assertEquals(List.of("BOX5"), dispatched);
        assertTrue(bay.getBoxIds().isEmpty());
        assertEquals(2, w.getQuantity(), "Toda a quantidade deve ser despachada, mesmo que insuficiente");
    }

@Test
final void testRelocateBox_successfulRelocation() {
    Bay oldBay = new Bay(data.getWarehouseId(), 0, 1, 2);
    oldBay.setSku("SKU1");
    oldBay.addBoxId("BOX1");
    data.addBay(oldBay);

    // Nova baia disponível
    Bay newBay = new Bay(data.getWarehouseId(), 0, 2, 2);
    newBay.setSku("SKU1");
    data.addBay(newBay);

    data.addItem(new Item("SKU1", "Produto Teste", "Categoria A", "Unidade", 1.0, 0.5));
    Wagon w = new Wagon("W1", "BOX1", "SKU1", 5, LocalDate.now().plusDays(10), Instant.now());
    data.addWagon(w);

    boolean success = operations.relocateBox("BOX1", 0, 2); // Coordenadas corretas para a baia existente

    assertTrue(success);
    assertFalse(oldBay.getBoxIds().contains("BOX1"));
    assertTrue(newBay.getBoxIds().contains("BOX1"));
}

    @Test
    final void testRelocateBox_withInvalidBoxId() {
        Bay bay = new Bay(data.getWarehouseId(), 0, 1, 2);
        data.addBay(bay);
        boolean success = operations.relocateBox("NOT_FOUND", 1, 1);
        assertFalse(success);
    }

    @Test
    final void testRelocateBox_toNonexistentBay() {
        Bay oldBay = new Bay(data.getWarehouseId(), 0, 1, 2);
        oldBay.setSku("SKU1");
        oldBay.addBoxId("BOX1");
        data.addBay(oldBay);

        data.addItem(new Item("SKU1", "Produto Teste", "Categoria A", "Unidade", 1.0, 0.5));
        Wagon w = new Wagon("W1", "BOX1", "SKU1", 5, null, Instant.now());
        data.addWagon(w);

        boolean success = operations.relocateBox("BOX1", 99, 99);

        // Esperado: falha
        assertFalse(success, "Deve retornar false porque a baia de destino não existe");
        assertFalse(oldBay.getBoxIds().contains("BOX1"));
    }

}
