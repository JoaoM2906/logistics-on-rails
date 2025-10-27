package Src.warehouse.test;

import org.junit.jupiter.api.Test;
import Src.warehouse.planning.*;
import Src.warehouse.planning.adapter.AllocationView;
import Src.warehouse.planning.model.PickingPlan;

import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.*;

class PickingPlannerTest {

    static class AV implements AllocationView {
        final String orderId; final int lineNo; final String sku; final int qty; final String boxId; final int aisle; final int bay;
        AV(String o,int l,String s,int q,String b,int a,int by){orderId=o;lineNo=l;sku=s;qty=q;boxId=b;aisle=a;bay=by;}
        public final String orderId(){return orderId;} public final int lineNo(){return lineNo;} public final String sku(){return sku;}
        public final int qty(){return qty;} public final String boxId(){return boxId;} public final int aisle(){return aisle;} public final int bay(){return bay;}
    }

    @Test
    final void split_ffd_createsTwoBatchesWhenOneDoesntFit() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",10,"B1",1,1), // 10kg
                new AV("O1",2,"A",15,"B2",1,2)  // 15kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg/unidade
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 20.0, PackingHeuristic.FFD, SplitPolicy.SPLIT);
        assertEquals(2, plan.getTrolleyCount());
    }

    @Test
    final void defer_bfd_movesWholeAllocationToNextBatch() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",12,"B1",1,1),
                new AV("O1",2,"A",12,"B2",1,2)
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 20.0, PackingHeuristic.BFD, SplitPolicy.DEFER);
        assertEquals(2, plan.getTrolleyCount());
    }

    @Test
    final void exceptionThrownForZeroTrolleyCapacity() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",10,"B1",1,1)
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
                new AV("O1",1,"A",10,"B1",1,1)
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
                new AV("O1",1,"A",5,"B1",1,1),
                new AV("O1",2,"A",7,"B2",1,2)
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.DEFER);
        assertEquals(1, plan.getTrolleyCount());
    }

    @Test
    final void splitPolicySplitAllowsPartialAllocations() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",15,"B1",1,1)
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 10.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        assertEquals(2, plan.getTrolleyCount());
    }

    @Test
    final void packingHeuristicFFDOrdersByDecreasingWeight() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",10,"B1",1,1), // 10kg
                new AV("O1",2,"B",5,"B2",1,2),  // 5kg
                new AV("O1",3,"C",8,"B3",1,3)   // 8kg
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
        PickingPlan plan = planner.plan(rows, uw, 15.0, PackingHeuristic.FFD, SplitPolicy.SPLIT);
        assertEquals(3, plan.getTrolleyCount());
    }

    @Test
    final void packingHeuristicFFProcessesInInputOrder() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",10,"B1",1,1), // 10kg
                new AV("O1",2,"B",5,"B2",1,2),  // 5kg
                new AV("O1",3,"C",8,"B3",1,3)   // 8kg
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
        PickingPlan plan = planner.plan(rows, uw, 15.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        assertEquals(3, plan.getTrolleyCount());
    }
    @Test
    final void emptyAllocationsResultInNoBatches() {
        List<AllocationView> rows = List.of();
        ToDoubleFunction<String> uw = sku -> 1.0;
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        assertEquals(0, plan.getTrolleyCount());
    }
    @Test
    final void exceptionThrownForZeroUnitWeightValue() {
        List<AllocationView> rows = List.of(new AV("O1",1,"ZERO",10,"B1",1,1));
        ToDoubleFunction<String> uw = sku -> 0.0;   // peso 0.0
        PickingPlanner planner = new PickingPlanner();
        assertThrows(IllegalArgumentException.class, () -> {
            planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        });
    }

    @Test
    final void exceptionThrownForNullUnitWeightFunction() {
        List<AllocationView> rows = List.of(new AV("O1",1,"A",1,"B1",1,1));
        PickingPlanner planner = new PickingPlanner();
        // troca IllegalArgumentException por NullPointerException se for esse o comportamento da tua implementação
        assertThrows(NullPointerException.class, () -> {
            planner.plan(rows, null, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        });
    }
    @Test
    final void exceptionThrownForNegativeTrolleyCapacity() {
        List<AllocationView> rows = List.of(new AV("O1",1,"A",1,"B1",1,1));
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
                new AV("O1",1,"A",10,"B1",1,1),
                new AV("O1",2,"B",5, "B2",1,2)
        );
        ToDoubleFunction<String> uw = sku -> "A".equals(sku) ? 1.0 : 2.0;
        PickingPlanner planner = new PickingPlanner();
        var plan = planner.plan(rows, uw, 10.0, PackingHeuristic.FFD, SplitPolicy.SPLIT);
        // não interessa o nº exato de trolleys; este teste serve para executar o ramo de empate
        assertTrue(plan.getTrolleyCount() >= 2);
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
                new AV("O1",1,"A",50,"B1",1,1) // 50kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.DEFER);
        assertEquals(1, plan.getUnschedulables().size());
    }

    @Test
    void singleLargeAllocationWithSplitResultsInMultipleBatches() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",50,"B1",1,1) // 50kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 20.0, PackingHeuristic.FF, SplitPolicy.SPLIT);
        assertEquals(3, plan.getTrolleyCount());
    }

    @Test
    void multipleAllocationsWithSomeUnschedulable() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",10,"B1",1,1), // 10kg
                new AV("O1",2,"B",30,"B2",1,2), // 30kg (unschedulable)
                new AV("O1",3,"C",5,"B3",1,3)   // 5kg
        );
        ToDoubleFunction<String> uw = sku -> 1.0; // 1 kg
        PickingPlanner planner = new PickingPlanner();
        PickingPlan plan = planner.plan(rows, uw, 15.0, PackingHeuristic.FF, SplitPolicy.DEFER);
        assertEquals(1, plan.getUnschedulables().size());
        assertEquals(1, plan.getTrolleyCount());
    }

    @Test
    void allocationsWithVaryingWeightsAndDeferPolicy() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",8,"B1",1,1),  // 8kg
                new AV("O1",2,"B",12,"B2",1,2), // 12kg
                new AV("O1",3,"C",6,"B3",1,3)   // 6kg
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
        PickingPlan plan = planner.plan(rows, uw, 15.0, PackingHeuristic.BFD, SplitPolicy.DEFER);
        assertEquals(2, plan.getTrolleyCount());
    }

    @Test
    void allocationsWithVaryingWeightsAndSplitPolicy() {
        List<AllocationView> rows = List.of(
                new AV("O1",1,"A",8,"B1",1,1),  // 8kg
                new AV("O1",2,"B",12,"B2",1,2), // 12kg
                new AV("O1",3,"C",6,"B3",1,3)   // 6kg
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
        PickingPlan plan = planner.plan(rows, uw, 15.0, PackingHeuristic.BFD, SplitPolicy.SPLIT);
        assertEquals(2, plan.getTrolleyCount());
    }

}
