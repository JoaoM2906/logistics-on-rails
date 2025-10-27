package Src.warehouse.ui;

import Src.warehouse.importer.WarehouseImporter;
import Src.warehouse.model.Item;
import Src.warehouse.planning.AllocationPlanner;
import Src.warehouse.planning.PackingHeuristic;
import Src.warehouse.planning.SplitPolicy;
import Src.warehouse.planning.adapter.AllocationView;
import Src.warehouse.planning.model.PickingLine;
import Src.warehouse.planning.model.PickingPlan;
import Src.warehouse.planning.model.TrolleyBatch;
import Src.warehouse.util.WarehouseData;
import Src.warehouse.util.WarehouseDataHolder;
import Src.warehouse.util.WarehouseOperations;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/**
 * CLI for Cargo Handling — exposes USEI01-05.
 */
public class ConsoleApp {

    private final Scanner in = new Scanner(System.in);
    private final WarehouseData data = WarehouseDataHolder.getInstance().getData();

    // saves the last result of USEI02 to be reused by USEI03
    private AllocationPlanner.PlanResult lastPlanResult;

    public static void main(String[] args) {
        new ConsoleApp().run();
    }

    private void run() {
        while (true) {
            System.out.println("\n=== Cargo Handling — CLI ===");
            System.out.println("1) Import CSVs (validation)");
            System.out.println("2) Unload Wagons (USEI01)");
            System.out.println("3) Eligibility & Allocation (USEI02)");
            System.out.println("4) Picking Plans (USEI03)");
            System.out.println("5) Pick Path Sequencing (USEI04)");
            System.out.println("6) Process Returns/Quarantine (USEI05)");
            System.out.println("7) View Quick Inventory Report");
            System.out.println("0) Exit");
            System.out.print("Option: ");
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
                    case "0" -> { System.out.println("See you soon!"); return; }
                    default -> System.out.println("Invalid option.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    // ========== 1) Import/Validation ==========
    private void doImport() {
        System.out.print("CSV Directory [Src.warehouse/Cargo Handling]: ");
        String dir = in.nextLine().trim();
        if (dir.isEmpty()) dir = "warehouse/Cargo Handling";

        WarehouseImporter wi = new WarehouseImporter();
        List<String> errors;
        try {
            errors = wi.importAll(dir);
        } catch (IOException e) {
            System.out.println("ERROR reading directory: " + e.getMessage());
            return;
        }

        if (errors == null || errors.isEmpty()) {
            System.out.println("Import completed without errors.");
        } else {
            System.out.println("Import completed with errors:");
            errors.forEach(System.out::println);
        }
    }

    // ========== 2) Unload (USEI01) ==========
    private void doUnload() {
        new WarehouseOperations().unloadWagons();

        System.out.println("\n=== Bay Status (after unload, FEFO/FIFO) ===");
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

    // ========== 3) Eligibility & Allocation (USEI02) ==========
    private void doEligibility() {
        System.out.print("Mode (strict|partial) [strict]: ");
        String modeStr = in.nextLine().trim().toLowerCase();
        AllocationPlanner.Mode mode =
                "partial".equals(modeStr) ? AllocationPlanner.Mode.PARTIAL : AllocationPlanner.Mode.STRICT;

        AllocationPlanner.PlanResult res = new AllocationPlanner().planAll(mode);
        lastPlanResult = res; // save for USEI03

        System.out.println("\n=== Status by line (Eligibility) ===");
        TablePrinter.print(res.eligibility, List.of(
                new Col<>("orderId", r -> r.orderId),
                new Col<>("lineNo",  r -> r.lineNo),
                new Col<>("sku",     r -> r.sku),
                new Col<>("req",     r -> r.requestedQty),
                new Col<>("alloc",   r -> r.allocatedQty),
                new Col<>("status",  r -> r.status)
        ));

        System.out.println("\n=== Allocations (fragments) ===");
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
        if (lastPlanResult == null) {
            System.out.println("First, run USEI02 (Eligibility & Allocation).");
            return;
        }

        System.out.print("Capacity per trolley (kg): ");
        double cap = parseDoublePositive(in.nextLine().trim(), "Invalid capacity.");

        System.out.print("Policy (SPLIT|DEFER) [SPLIT]: ");
        String pStr = in.nextLine().trim().toUpperCase();
        SplitPolicy policy = "DEFER".equals(pStr) ? SplitPolicy.DEFER : SplitPolicy.SPLIT;

        // reuse the allocations calculated in USEI02
        List<AllocationView> views = lastPlanResult.allocations.stream()
                .map(ARView::new)
                .collect(Collectors.toList());

        // --- DEBUG: check for duplicates in allocations ---
        System.out.println("DEBUG: generated allocations = " + lastPlanResult.allocations.size());
        long unique = lastPlanResult.allocations.stream()
                .map(ar -> ar.orderId + "#" + ar.lineNo + "#" + ar.sku + "#" + ar.boxId)
                .distinct().count();
        System.out.println("DEBUG: unique allocations = " + unique);
        // ---------------------------------------------------

        ToDoubleFunction<String> unitWeightFn = sku -> {
            Item it = data.getItems().get(sku);
            if (it == null) throw new IllegalArgumentException("Unknown SKU without item: " + sku);
            return it.getUnitWeight();
        };

        // runs ALL heuristics and displays them side by side
        Map<PackingHeuristic, PickingPlan> results = new LinkedHashMap<>();
        for (PackingHeuristic h : new PackingHeuristic[]{PackingHeuristic.FF, PackingHeuristic.FFD, PackingHeuristic.BFD}) {
            PickingPlan plan = new Src.warehouse.planning.PickingPlanner().plan(views, unitWeightFn, cap, h, policy);
            results.put(h, plan);

            System.out.printf("%n=== Picking Plan — %s / %s ===%n", h, policy);
            printPlan(plan);
        }

        // --- comparative summary at the end ---
        System.out.println("\n=== Summary — Comparison of Heuristics ===");
        System.out.printf("%-6s  %-9s  %-18s%n", "Heur.", "Trolleys", "Avarage Utilisation");
        System.out.println("----------------------------------------");
        for (var e : results.entrySet()) {
            PackingHeuristic h = e.getKey();
            PickingPlan plan = e.getValue();
            int t = plan.getTrolleyCount();
            double avgUtil = averageUtilisation(plan);
            System.out.printf("%-6s  %-9d  %6.2f%%%n", h, t, avgUtil * 100.0);
        }
    }

    private void printPlan(PickingPlan plan) {
        System.out.println("Trolleys: " + plan.getTrolleyCount());

        // [PARTIAL] label if the same (orderId,lineNo) appears in >1 trolleys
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

    private double averageUtilisation(PickingPlan plan) {
        if (plan.getTrolleyCount() == 0) return 0.0;
        double sum = 0.0;
        for (TrolleyBatch tb : plan.getTrolleys()) sum += tb.utilisation();
        return sum / plan.getTrolleyCount();
    }

    // ========== 5) Pick Path Sequencing (USEI04) ==========
    private void doPickPathSequencing() {
        System.out.print("Capacity per trolley (kg) to generate the plan [e.g.: 200]: ");
        double cap = parseDoublePositive(in.nextLine().trim(), "Invalid capacity.");

        System.out.print("Heuristic (FF|FFD|BFD) [FF]: ");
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
            if (it == null) throw new IllegalArgumentException("Unknown SKU without item: " + sku);
            return it.getUnitWeight();
        };
        PickingPlan plan = new Src.warehouse.planning.PickingPlanner().plan(
                views, unitWeightFn, cap, heuristic, SplitPolicy.SPLIT);

        if (plan.getTrolleyCount() == 0) {
            System.out.println("No trolley generated. Check allocations.");
            return;
        }

        System.out.printf("There are %d trolleys. Which one do you want to sequence? [1..%d]: ",
                plan.getTrolleyCount(), plan.getTrolleyCount());
        int idx = parseIntRange(in.nextLine().trim(), 1, plan.getTrolleyCount(), "Invalid index.");
        TrolleyBatch tb = plan.getTrolleys().get(idx - 1);

        // Merge duplicate bays
        Map<Coord, Integer> bayQty = new LinkedHashMap<>();
        for (PickingLine pl : tb.getLines()) {
            Coord c = new Coord(pl.getAisle(), pl.getBay());
            bayQty.merge(c, pl.getQty(), Integer::sum);
        }
        List<Coord> stops = new ArrayList<>(bayQty.keySet());
        if (stops.isEmpty()) {
            System.out.println("Trolley without stops (bays).");
            return;
        }

        // Strategy A — Deterministic sweep
        List<Coord> strategyA = new ArrayList<>(stops);
        strategyA.sort(Comparator.comparingInt((Coord c) -> c.aisle).thenComparingInt(c -> c.bay));
        int distA = totalDistance(strategyA);
        System.out.println("\n=== USEI04 — Strategy A (Deterministic sweep) ===");
        printPath(strategyA, bayQty);
        System.out.println("Total distance: " + distA);

        // Strategy B — Nearest-Neighbour
        List<Coord> strategyB = nearestNeighbour(stops);
        int distB = totalDistance(strategyB);
        System.out.println("\n=== USEI04 — Strategy B (Nearest-Neighbour) ===");
        printPath(strategyB, bayQty);
        System.out.println("Total distance: " + distB);
    }

    // Distance D((a1,b1),(a2,b2)) as stated:
    //  - If same aisle: |b1 - b2|
    //  - If it´s different: b1 + |a1 - a2|*3 + b2 (via main corridor (0,*))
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
        Coord current = new Coord(0, 0); // start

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
        System.out.print("Audit log path [Src.warehouse/Cargo Handling/returns_audit.log]: ");
        String log = in.nextLine().trim();
        if (log.isEmpty()) log = "warehouse/Cargo Handling/returns_audit.log";

        WarehouseOperations ops = new WarehouseOperations();
        try {
            Method m = WarehouseOperations.class.getMethod("processReturns", String.class);
            Object result = m.invoke(ops, log);

            System.out.println("\n=== USEI05 — Returns processed ===");
            if (result instanceof Collection) {
                Collection<?> col = (Collection<?>) result;
                for (Object line : col) {
                    System.out.println("  " + String.valueOf(line));
                }
            } else if (result != null) {
                System.out.println(String.valueOf(result));
            } else {
                System.out.println("Completed. Check the audit file: " + log);
            }
        } catch (NoSuchMethodException nsme) {
            System.out.println("Attention: the returns operation is not implemented in the domain (processReturns).");
            System.out.println("Suggestion: implement WarehouseOperations.processReturns(String logPath) as stated.");
        } catch (Exception e) {
            System.out.println("Error processing returns: " + e.getMessage());
        }
    }

    // ========== 7) Quick report ==========
    private void doQuickReport() {
        System.out.println("\n=== Inventory by Bay (snapshot " + LocalDateTime.now() + ") ===");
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

    // Adapter for AllocationRow -> AllocationView (located inside ConsoleApp)
    private static class ARView implements AllocationView {
        private final Src.warehouse.planning.AllocationRow ar;
        ARView(Src.warehouse.planning.AllocationRow ar) { this.ar = ar; }
        public final String orderId() { return ar.orderId; }
        public final int lineNo()     { return ar.lineNo; }
        public final String sku()     { return ar.sku; }
        public final int qty()        { return ar.qty; }
        public final String boxId()   { return ar.boxId; }
        public final int aisle()      { return ar.aisleIndex; }
        public final int bay()        { return ar.bayNumber; }
    }
}
