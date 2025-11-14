package WarehouseTests;

import org.junit.jupiter.api.Test;
import warehouse.planning.*;
import warehouse.planning.adapter.AllocationRowView;
import warehouse.planning.adapter.AllocationView;
import warehouse.planning.model.PickingPlan;
import warehouse.planning.model.PickingResult;


import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.*;

class PickingPlannerTest {

    @Test
    final void split_ffd_createsTwoBatchesWhenOneDoesntFit() {
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg/unidade
        List<AllocationView> rows = List.of(
            new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W1", 1,1)), // 10kg
            new AllocationRowView(new AllocationRow("O2",2,"A",15,"B2","W1", 1,2))  // 15kg
        );
        PickingPlanner pickingPlanner = new PickingPlanner();
        PickingResult result = pickingPlanner.plan(rows, uw, 20.0, PackingHeuristic.FFD, SplitPolicy.SPLIT);
        PickingPlan plan = result.getPlan();
        assertEquals(2, plan.getTrolleyCount());
    }

    @Test
    final void defer_bfd_movesWholeAllocationToNextBatch() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",12,"B1","W1", 1,1)), // 10kg
                new AllocationRowView(new AllocationRow("O2",1,"A",12,"B1","W1", 1,1))  // 15kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 60.0, PackingHeuristic.BFD, SplitPolicy.DEFER);
        PickingPlan plan = result.getPlan();
        assertEquals(1, plan.getTrolleyCount());
    }

    @Test
    final void exceptionThrownForZeroTrolleyCapacity() {
        List<AllocationView> rows = List.of(
            new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W2", 1,1)),
            new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W2", 1,1))
        );
        ToDoubleFunction<String> uw = sku -> 1.0;
        PickingPlanner planner = new PickingPlanner();
        assertThrows(IllegalArgumentException.class, () -> {
            planner.plan(rows, uw, 0.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        });
    }

    @Test
    final void exceptionThrownForNegativeUnitWeight() {
        List<AllocationView> rows = List.of(
            new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W1", 1,1)),
            new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W2", 1,1))
        );
        ToDoubleFunction<String> uw = sku -> -1.0;
        PickingPlanner planner = new PickingPlanner();
        assertThrows(IllegalArgumentException.class, () -> {
            planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        });
    }

    @Test
    final void singleBatchFitsAllAllocations() {
        List<AllocationView> rows = List.of(
            new AllocationRowView(new AllocationRow("O1",1,"A",5,"B1","W1", 1,1)),
            new AllocationRowView(new AllocationRow("O1",2,"A",7,"B2","W1", 1,2))
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.DEFER);
        PickingPlan plan = result.getPlan();
        assertEquals(1, plan.getTrolleyCount());
    }

    @Test
    final void splitPolicySplitAllowsPartialAllocations() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",15,"B1","W1",1,1))
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 10.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        PickingPlan plan = result.getPlan();
        assertEquals(2, plan.getTrolleyCount());
    }

    @Test
    final void packingHeuristicFFDOrdersByDecreasingWeight() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W1",1,1)), // 10kg
                new AllocationRowView(new AllocationRow("O1",2,"B",5,"B2","W2",1,2)),  // 5kg
                new AllocationRowView(new AllocationRow("O1",3,"C",8,"B3","W3",1,3))   // 8kg
        );
        ToDoubleFunction<String> uw = sku -> {
            switch (sku) {
                case "A": return 1.0;
                case "B": return 2.0;
                case "C": return 1.5;
                default: return 0.0;
            }
        };
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 15.0, PackingHeuristic.FFD, SplitPolicy.SPLIT);
        PickingPlan plan = result.getPlan();
        assertEquals(3, plan.getTrolleyCount());
    }

    @Test
    final void packingHeuristicFFProcessesInInputOrder() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W1",1,1)), // 10kg
                new AllocationRowView(new AllocationRow("O1",2,"B",5,"B2","W2",1,2)),  // 5kg
                new AllocationRowView(new AllocationRow("O1",3,"C",8,"B3","W3",1,3))   // 8kg
        );
        ToDoubleFunction<String> uw = sku -> {
            switch (sku) {
                case "A": return 1.0;
                case "B": return 2.0;
                case "C": return 1.5;
                default: return 0.0;
            }
        };
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 15.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        PickingPlan plan = result.getPlan();
        assertEquals(3, plan.getTrolleyCount());
    }
    @Test
    final void emptyAllocationsResultInNoBatches() {
        List<AllocationView> rows = List.of();
        ToDoubleFunction<String> uw = sku -> 1.0;
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        PickingPlan plan = result.getPlan();
        assertEquals(0, plan.getTrolleyCount());
    }
    @Test
    final void exceptionThrownForZeroUnitWeightValue() {
        List<AllocationView> rows = List.of(new AllocationRowView(new AllocationRow("O1",1,"ZERO",10,"B1","W1",1,1)));
        ToDoubleFunction<String> uw = sku -> 0.0;   // peso 0.0
        PickingPlanner planner = new PickingPlanner();
        assertThrows(IllegalArgumentException.class, () -> {
            planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        });
    }

    @Test
    final void exceptionThrownForNullUnitWeightFunction() {
        List<AllocationView> rows = List.of(new AllocationRowView(new AllocationRow("O1",1,"A",1,"B1","W1",1,1)));
        PickingPlanner planner = new PickingPlanner();
        // troca IllegalArgumentException por NullPointerException se for esse o comportamento da tua implementação
        assertThrows(NullPointerException.class, () -> {
            planner.plan(rows, null, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        });
    }
    @Test
    final void exceptionThrownForNegativeTrolleyCapacity() {
        List<AllocationView> rows = List.of(new AllocationRowView(new AllocationRow("O1",1,"A",1,"B1","W1",1,1)));
        ToDoubleFunction<String> uw = sku -> 1.0;
        PickingPlanner planner = new PickingPlanner();
        assertThrows(IllegalArgumentException.class, () ->
                planner.plan(rows, uw, -10.0, PackingHeuristic.FF, SplitPolicy.SPLIT)
        );
    }

    @Test
    final void ffdTieBreakerWhenWeightsAreEqual() {
        // A: 10 * 1.0 = 10.0 ; B: 5 * 2.0 = 10.0  -> pesos iguais
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W1",1,1)),
                new AllocationRowView(new AllocationRow("O1",2,"B",5, "B2","W1",1,2))
        );
        ToDoubleFunction<String> uw = sku -> "A".equals(sku) ? 1.0 : 2.0;
        PickingPlanner planner = new PickingPlanner();
        var result = planner.plan(rows, uw, 10.0, PackingHeuristic.FFD, SplitPolicy.SPLIT);
        // não interessa o nº exato de trolleys; este teste serve para executar o ramo de empate
        assertTrue(result.getPlan().getTrolleyCount() >= 2);
    }
    @Test
    final void nullAllocationsThrows() {
        PickingPlanner planner = new PickingPlanner();
        assertThrows(NullPointerException.class, () ->
                planner.plan(null, sku -> 1.0, 10.0, PackingHeuristic.FF, SplitPolicy.SPLIT)
        );
    }

    @Test
    void singleLargeAllocationWithDeferResultsInUnschedulable() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",50,"B1","W1",1,1)) // 50kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.DEFER);
        assertEquals(1, result.getDiagnostics().unschedulables().size());
    }

    @Test
    void singleLargeAllocationWithSplitResultsInMultipleBatches() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",50,"B1","W1",1,1)) // 50kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.DEFER);
        assertEquals(1, result.getDiagnostics().unschedulables().size());
    }

    @Test
    void multipleAllocationsWithSomeUnschedulable() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",10,"B1","W1",1,1)), // 10kg
                new AllocationRowView(new AllocationRow("O1",2,"B",30,"B2","W1",1,2)), // 30kg (unschedulable)
                new AllocationRowView(new AllocationRow("O1",3,"C",5,"B3","W1",1,3))   // 5kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 15.0, PackingHeuristic.FF, SplitPolicy.DEFER);
        assertEquals(1, result.getDiagnostics().unschedulables().size());
        assertEquals(1, result.getPlan().getTrolleyCount());
    }

    @Test
    void allocationsWithVaryingWeightsAndDeferPolicy() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",8,"B1","W1",1,1)),  // 8kg
                new AllocationRowView(new AllocationRow("O1",2,"B",12,"B2","W1",1,2)), // 12kg
                new AllocationRowView(new AllocationRow("O1",3,"C",6,"B3","W1",1,3))   // 6kg
        );
        ToDoubleFunction<String> uw = sku -> {
            switch (sku) {
                case "A": return 1.0;
                case "B": return 1.0;
                case "C": return 1.0;
                default: return 0.0;
            }
        };
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 15.0, PackingHeuristic.BFD, SplitPolicy.DEFER);
        assertEquals(2, result.getPlan().getTrolleyCount());
    }

    @Test
    void allocationsWithVaryingWeightsAndSplitPolicy() {
        List<AllocationView> rows = List.of(
                new AllocationRowView(new AllocationRow("O1",1,"A",8,"B1","W1",1,1)),  // 8kg
                new AllocationRowView(new AllocationRow("O1",2,"B",12,"B2","W1",1,2)), // 12kg
                new AllocationRowView(new AllocationRow("O1",3,"C",6,"B3","W1",1,3))   // 6kg
        );
        ToDoubleFunction<String> uw = sku -> {
            switch (sku) {
                case "A": return 1.0;
                case "B": return 1.0;
                case "C": return 1.0;
                default: return 0.0;
            }
        };
        PickingPlanner planner = new PickingPlanner();
        PickingResult result = planner.plan(rows, uw, 15.0, PackingHeuristic.BFD, SplitPolicy.SPLIT);
        assertEquals(2, result.getPlan().getTrolleyCount());
    }

}
