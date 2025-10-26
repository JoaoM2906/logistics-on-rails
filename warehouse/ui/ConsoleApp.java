package warehouse.ui;

import warehouse.importer.WarehouseImporter;
import warehouse.model.Item;
import warehouse.planning.AllocationPlanner;
import warehouse.planning.AllocationRow;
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
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * CLI para USLP02 (LAPR3): acesso textual às operações de Cargo Handling e resultados.
 * Expõe USEI01..USEI05 e relatórios rápidos.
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
            System.out.println("1) Importar CSVs (validação)");
            System.out.println("2) Descarregar Vagões (USEI01)");
            System.out.println("3) Elegibilidade & Alocação (USEI02)");
            System.out.println("4) Picking Plans (USEI03)");
            System.out.println("5) Pick Path Sequencing (USEI04)");
            System.out.println("6) Processar Devoluções / Quarentena (USEI05)");
            System.out.println("7) Ver Relatório Rápido do Inventário");
            System.out.println("0) Sair");
            System.out.print("Opção: ");
            String op = in.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> doImport();
                    case "2" -> doUnload();
                    case "3" -> doEligibility();
                    case "4" -> doPicking();
                    case "5" -> doPickPathSequencing();
                    case "6" -> doReturns();
                    case "7" -> doQuickReport();
                    case "0" -> { System.out.println("Até já!"); return; }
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
                        .comparingInt(b -> b.getAisleIndex() * 100000 + b.getBayNumber()))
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

        AllocationPlanner.PlanResult res = new AllocationPlanner().planAll(AllocationPlanner.Mode.STRICT);

        List<AllocationView> views = res.allocations.stream()
                .map(ARView::new)
                .collect(Collectors.toList());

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

    // ========== 5) Pick Path Sequencing (USEI04) ==========

    private void doPickPathSequencing() {
        System.out.print("Capacidade por trolley (kg) para gerar o plano [ex.: 200]: ");
        double cap = parseDoublePositive(in.nextLine().trim(), "Capacidade inválida.");

        System.out.print("Heurística (FF|FFD|BFD) [FF]: ");
        String hStr = in.nextLine().trim().toUpperCase();
        PackingHeuristic heuristic = switch (hStr) {
            case "FFD" -> PackingHeuristic.FFD;
            case "BFD" -> PackingHeuristic.BFD;
            default    -> PackingHeuristic.FF;
        };

        AllocationPlanner.PlanResult res = new AllocationPlanner().planAll(AllocationPlanner.Mode.STRICT);
        List<AllocationView> views = res.allocations.stream().map(ARView::new).collect(Collectors.toList());

        ToDoubleFunction<String> unitWeightFn = sku -> {
            Item it = data.getItems().get(sku);
            if (it == null) throw new IllegalArgumentException("SKU desconhecido sem item: " + sku);
            return it.getUnitWeight();
        };
        PickingPlan plan = new warehouse.planning.PickingPlanner().plan(
                views, unitWeightFn, cap, heuristic, SplitPolicy.SPLIT);

        if (plan.getTrolleyCount() == 0) {
            System.out.println("Nenhum trolley gerado. Verifique as alocações.");
            return;
        }

        System.out.printf("Existem %d trolleys. Qual quer sequenciar? [1..%d]: ",
                plan.getTrolleyCount(), plan.getTrolleyCount());
        int idx = parseIntRange(in.nextLine().trim(), 1, plan.getTrolleyCount(), "Índice inválido.");
        TrolleyBatch tb = plan.getTrolleys().get(idx - 1);

        // Merge de bays duplicados
        Map<Coord, Integer> bayQty = new LinkedHashMap<>();
        for (PickingLine pl : tb.getLines()) {
            Coord c = new Coord(pl.getAisle(), pl.getBay());
            bayQty.merge(c, pl.getQty(), Integer::sum);
        }
        List<Coord> stops = new ArrayList<>(bayQty.keySet());
        if (stops.isEmpty()) {
            System.out.println("Trolley sem paragens (bays).");
            return;
        }

        // Strategy A — Deterministic sweep
        List<Coord> strategyA = new ArrayList<>(stops);
        strategyA.sort(Comparator.comparingInt((Coord c) -> c.aisle).thenComparingInt(c -> c.bay));
        int distA = totalDistance(strategyA);
        System.out.println("\n=== USEI04 — Strategy A (Deterministic sweep) ===");
        printPath(strategyA, bayQty);
        System.out.println("Distância total: " + distA);

        // Strategy B — Nearest-Neighbour (sem lambda com var mutável)
        List<Coord> strategyB = nearestNeighbour(stops);
        int distB = totalDistance(strategyB);
        System.out.println("\n=== USEI04 — Strategy B (Nearest-Neighbour) ===");
        printPath(strategyB, bayQty);
        System.out.println("Distância total: " + distB);
    }

    // Distância D((a1,b1),(a2,b2)) conforme enunciado:
    //  - Se mesmo aisle: |b1 - b2|
    //  - Se diferente: b1 + |a1 - a2|*3 + b2   (via corredor principal (0,*))
    private int d(Coord c1, Coord c2) {
        if (c1.aisle == c2.aisle) return Math.abs(c1.bay - c2.bay);
        return c1.bay + Math.abs(c1.aisle - c2.aisle) * 3 + c2.bay;
    }

    private int totalDistance(List<Coord> seq) {
        Coord prev = new Coord(0, 0); // c0 = (0,0)
        int total = 0;
        for (Coord c : seq) {
            total += d(prev, c);
            prev = c;
        }
        return total;
    }


    private List<Coord> nearestNeighbour(List<Coord> stops) {
        List<Coord> remaining = new ArrayList<>(stops);
        List<Coord> path = new ArrayList<>();
        Coord current = new Coord(0, 0); // início

        while (!remaining.isEmpty()) {
            Coord best = null;
            int bestDist = Integer.MAX_VALUE;
            for (Coord cand : remaining) {
                int dist = d(current, cand);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = cand;
                }
            }
            path.add(best);
            remaining.remove(best);
            current = best;
        }
        return path;
    }

    private void printPath(List<Coord> seq, Map<Coord,Integer> qty) {
        for (Coord c : seq) {
            int q = qty.getOrDefault(c, 0);
            System.out.printf("  -> (aisle=%d, bay=%d)  qtyTotal=%d%n", c.aisle, c.bay, q);
        }
    }

    private static final class Coord {
        final int aisle, bay;
        Coord(int aisle, int bay) { this.aisle = aisle; this.bay = bay; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Coord c)) return false;
            return aisle == c.aisle && bay == c.bay;
        }
        @Override public int hashCode() { return Objects.hash(aisle, bay); }
    }

    // ========== 6) Returns & Quarantine (USEI05) ==========

    private void doReturns() {
        System.out.print("Caminho do log de auditoria [warehouse/Cargo Handling/returns_audit.log]: ");
        String log = in.nextLine().trim();
        if (log.isEmpty()) log = "warehouse/Cargo Handling/returns_audit.log";

        WarehouseOperations ops = new WarehouseOperations();


        try {
            Method m = WarehouseOperations.class.getMethod("processReturns", String.class);
            Object result = m.invoke(ops, log);

            System.out.println("\n=== USEI05 — Devoluções processadas ===");
            if (result instanceof Collection) {
                Collection<?> col = (Collection<?>) result;
                for (Object line : col) {
                    System.out.println("  " + String.valueOf(line));
                }
            } else if (result != null) {
                System.out.println(String.valueOf(result));
            } else {
                System.out.println("Concluído. Verifica o ficheiro de auditoria: " + log);
            }
        } catch (NoSuchMethodException nsme) {
            System.out.println("Atenção: a operação de devoluções não está implementada no domínio (processReturns).");
            System.out.println("Sugestão: implementa WarehouseOperations.processReturns(String logPath) conforme o enunciado.");
        } catch (Exception e) {
            System.out.println("Erro ao processar devoluções: " + e.getMessage());
        }
    }

    // ========== 7) Relatório rápido ==========

    private void doQuickReport() {
        System.out.println("\n=== Inventário por Bay (snapshot " + LocalDateTime.now() + ") ===");
        TablePrinter.print(
                data.getBays().stream()
                        .sorted(Comparator
                                .comparingInt(b -> b.getAisleIndex() * 100000 + b.getBayNumber()))
                        .toList(),
                List.of(
                        new Col<>("aisle", b -> b.getAisleIndex()),
                        new Col<>("bay",   b -> b.getBayNumber()),
                        new Col<>("sku",   b -> Optional.ofNullable(b.getSku()).orElse("-")),
                        new Col<>("boxes", b -> b.getBoxIds().size())
                )
        );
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

    private int parseIntRange(String s, int min, int max, String err) {
        try {
            int v = Integer.parseInt(s);
            if (v < min || v > max) throw new IllegalArgumentException(err);
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(err);
        }
    }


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
