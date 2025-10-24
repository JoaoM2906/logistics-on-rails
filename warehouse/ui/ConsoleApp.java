package warehouse.ui;

import warehouse.importer.WarehouseImporter;
import warehouse.model.Item;
import warehouse.planning.AllocationPlanner;
import warehouse.planning.AllocationRow;
import warehouse.planning.EligibilityRow;
import warehouse.planning.PackingHeuristic;
import warehouse.planning.SplitPolicy;
import warehouse.planning.adapter.AllocationView;
import warehouse.planning.model.PickingLine;
import warehouse.planning.model.PickingPlan;
import warehouse.planning.model.TrolleyBatch;
import warehouse.util.WarehouseData;
import warehouse.util.WarehouseDataHolder;
import warehouse.util.WarehouseOperations;

import java.io.IOException;
import java.util.*;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * CLI para USLP2: acesso textual às operações de Cargo Handling e respetivos resultados.
 * Menu:
 *   1) Importar CSVs (validação + erros)
 *   2) Descarregar vagões (USEI01) + estado de baias
 *   3) Elegibilidade & Alocação (USEI02) + impressão tabular
 *   4) Planos de Picking (USEI03) + impressão por trolley
 *   5) Sair
 */
public class ConsoleApp {

    private final Scanner in = new Scanner(System.in);
    private final WarehouseData data = WarehouseDataHolder.getInstance().getData();

    public static void main(String[] args) {
        new ConsoleApp().run();
    }

    private void run() {
        while (true) {
            System.out.println("\n=== Cargo Handling — CLI ===");
            System.out.println("1) Importar CSVs");
            System.out.println("2) Descarregar Vagões (USEI01)");
            System.out.println("3) Elegibilidade & Alocação (USEI02)");
            System.out.println("4) Picking Plans (USEI03)");
            System.out.println("5) Sair");
            System.out.print("Opção: ");
            String op = in.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> doImport();
                    case "2" -> doUnload();
                    case "3" -> doEligibility();
                    case "4" -> doPicking();
                    case "5" -> { System.out.println("Até já!"); return; }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("ERRO: " + e.getMessage());
            }
        }
    }

    // ========== 1) Importação/Validação ==========

    private void doImport() {
        System.out.print("Diretório dos CSVs [warehouse/Cargo Handling]: ");
        String dir = in.nextLine().trim();
        if (dir.isEmpty()) dir = "warehouse/Cargo Handling";

        WarehouseImporter wi = new WarehouseImporter();
        List<String> errors;
        try {
            errors = wi.importAll(dir);
        } catch (IOException e) {
            System.out.println("ERRO a ler diretório: " + e.getMessage());
            return;
        }

        if (errors == null || errors.isEmpty()) {
            System.out.println("Import concluído sem erros.");
        } else {
            System.out.println("Import concluído com erros:");
            errors.forEach(System.out::println);
        }
    }

    // ========== 2) Descarregar (USEI01) ==========

    private void doUnload() {
        new WarehouseOperations().unloadWagons();

        System.out.println("\n=== Estado das Baias (após unload, FEFO/FIFO) ===");
        data.getBays().stream()
                .sorted(Comparator
                        .comparingInt(b -> b.getAisleIndex()*100000 + b.getBayNumber()))
                .forEach(bay -> {
                    String sku = bay.getSku();
                    List<String> boxes = bay.getBoxIds();
                    System.out.printf("A/B %d/%d  SKU=%s  Boxes=%s%n",
                            bay.getAisleIndex(), bay.getBayNumber(),
                            sku == null ? "-" : sku,
                            boxes);
                });
    }

    // ========== 3) Elegibilidade & Alocação (USEI02) ==========

    private void doEligibility() {
        System.out.print("Modo (strict|partial) [strict]: ");
        String modeStr = in.nextLine().trim().toLowerCase();
        AllocationPlanner.Mode mode =
                "partial".equals(modeStr) ? AllocationPlanner.Mode.PARTIAL : AllocationPlanner.Mode.STRICT;

        AllocationPlanner.PlanResult res = new AllocationPlanner().planAll(mode);

        System.out.println("\n=== Status por linha (Elegibilidade) ===");
        TablePrinter.print(res.eligibility, List.of(
                new Col<>("orderId", r -> r.orderId),
                new Col<>("lineNo",  r -> r.lineNo),
                new Col<>("sku",     r -> r.sku),
                new Col<>("req",     r -> r.requestedQty),
                new Col<>("alloc",   r -> r.allocatedQty),
                new Col<>("status",  r -> r.status)
        ));

        System.out.println("\n=== Alocações (fragmentos) ===");
        TablePrinter.print(res.allocations, List.of(
                new Col<>("orderId", r -> r.orderId),
                new Col<>("lineNo",  r -> r.lineNo),
                new Col<>("sku",     r -> r.sku),
                new Col<>("qty",     r -> r.qty),
                new Col<>("boxId",   r -> r.boxId),
                new Col<>("aisle",   r -> r.aisleIndex),
                new Col<>("bay",     r -> r.bayNumber)
        ));
    }

    // ========== 4) Picking (USEI03) ==========

    private void doPicking() {
        System.out.print("Capacidade por trolley (kg): ");
        double cap = parseDoublePositive(in.nextLine().trim(), "Capacidade inválida.");

        System.out.print("Heurística (FF|FFD|BFD) [FF]: ");
        String hStr = in.nextLine().trim().toUpperCase();
        PackingHeuristic heuristic = switch (hStr) {
            case "FFD" -> PackingHeuristic.FFD;
            case "BFD" -> PackingHeuristic.BFD;
            default    -> PackingHeuristic.FF;
        };

        System.out.print("Política (SPLIT|DEFER) [SPLIT]: ");
        String pStr = in.nextLine().trim().toUpperCase();
        SplitPolicy policy = "DEFER".equals(pStr) ? SplitPolicy.DEFER : SplitPolicy.SPLIT;

        // Reutiliza o resultado de alocação STRICT
        AllocationPlanner.PlanResult res = new AllocationPlanner().planAll(AllocationPlanner.Mode.STRICT);


        List<AllocationView> views = res.allocations.stream()
                .map(ARView::new)
                .collect(Collectors.toList());

        // Função peso unitário por SKU
        ToDoubleFunction<String> unitWeightFn = sku -> {
            Item it = data.getItems().get(sku);
            if (it == null) throw new IllegalArgumentException("SKU desconhecido sem item: " + sku);
            return it.getUnitWeight();
        };

        PickingPlan plan = new warehouse.planning.PickingPlanner().plan(
                views, unitWeightFn, cap, heuristic, policy);

        System.out.printf("%n=== Picking Plan — %s / %s ===%n", heuristic, policy);
        System.out.println("Trolleys: " + plan.getTrolleyCount());

        // etiqueta [PARTIAL] se a mesma (orderId,lineNo) surgir em >1 trolleys
        Map<String,Integer> globalCount = new HashMap<>();
        for (TrolleyBatch tb : plan.getTrolleys()) {
            for (PickingLine pl : tb.getLines()) {
                String key = pl.getOrderId()+"#"+pl.getLineNo();
                globalCount.merge(key, 1, Integer::sum);
            }
        }

        int idx = 1;
        for (TrolleyBatch tb : plan.getTrolleys()) {
            double utilPct = tb.utilisation() * 100.0;
            System.out.printf("Trolley #%d  used=%.2f/%.2f kg  (%.0f%%)%n",
                    idx++, tb.getUsedKg(), tb.getCapacityKg(), utilPct);

            for (PickingLine pl : tb.getLines()) {
                String partialTag = (globalCount.getOrDefault(pl.getOrderId()+"#"+pl.getLineNo(), 0) > 1)
                        ? " [PARTIAL]" : "";
                System.out.printf("  Order %s  Line %d  SKU %s  box %s  A/B %d/%d  qty %d  weight=%.2f%s%n",
                        pl.getOrderId(), pl.getLineNo(), pl.getSku(), pl.getBoxId(),
                        pl.getAisle(), pl.getBay(), pl.getQty(), pl.getWeightKg(), partialTag);
            }
        }
    }

    // ===== Helpers =====

    private double parseDoublePositive(String s, String err) {
        try {
            double v = Double.parseDouble(s);
            if (v <= 0) throw new IllegalArgumentException(err);
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(err);
        }
    }

    /** Adaptador AllocationRow -> AllocationView exigido pelo PickingPlanner. */
    private static class ARView implements AllocationView {
        private final AllocationRow ar;
        ARView(AllocationRow ar) { this.ar = ar; }
        public String orderId() { return ar.orderId; }
        public int lineNo()     { return ar.lineNo; }
        public String sku()     { return ar.sku; }
        public int qty()        { return ar.qty; }
        public String boxId()   { return ar.boxId; }
        public int aisle()      { return ar.aisleIndex; }
        public int bay()        { return ar.bayNumber; }
    }
}
