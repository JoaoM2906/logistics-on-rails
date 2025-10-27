package warehouse;

import warehouse.importer.WarehouseImporter;
import warehouse.model.Bay;
import warehouse.util.WarehouseData;
import warehouse.util.WarehouseDataHolder;
import warehouse.util.WarehouseOperations;

import warehouse.planning.AllocationPlanner;
import warehouse.planning.PackingHeuristic;
import warehouse.planning.PickingPlanner;
import warehouse.planning.SplitPolicy;
import warehouse.planning.adapter.AllocationView;
import warehouse.planning.adapter.AllocationRowView;
import warehouse.planning.model.PickingLine;
import warehouse.planning.model.PickingPlan;
import warehouse.planning.model.TrolleyBatch;

// US04 routing imports
import warehouse.routing.PathStrategy;
import warehouse.routing.PickPathPlanner;
import warehouse.routing.PickPathResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.ToDoubleFunction;

/**
 * Main class to run the warehouse import with configurable directory path and persistent interaction.
 */
public class Main {

    private static List<String> allErrors = new ArrayList<>();

    static WarehouseData data = WarehouseDataHolder.getInstance().getData();

    // ==== PT-PT formatting for kg (2 digits, no thousands separator) ====
    private static final NumberFormat NF_PT;
    static {
        NF_PT = NumberFormat.getNumberInstance(new Locale("pt", "PT"));
        NF_PT.setMinimumFractionDigits(2);
        NF_PT.setMaximumFractionDigits(2);
        NF_PT.setGroupingUsed(false);
    }
    private static String fmtKg(double v) { synchronized (NF_PT) { return NF_PT.format(v); } }
    // =====================================================================

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String directoryPath = getDirectoryPath(args, scanner);

        if (directoryPath != null) {
            performImports(directoryPath);
            displayReport();
        }

        // Persistent loop
        while (true) {
            System.out.println("\nOptions:");
            System.out.println("1. View report");
            System.out.println("2. Re-import files");
            System.out.println("3. Unload Wagons");
            System.out.println("4. Dispatch Boxes");
            System.out.println("5. Relocate Box");
            System.out.println("6. Exit");
            System.out.println("7. Plan Orders (US02)");
            System.out.println("8. Picking Plans (US03)");
            System.out.println("9. Pick Path Sequencing (US04)");
            System.out.println("10. Process Returns (US05)");
            System.out.print("Enter choice (1-10): ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    displayReport();
                    break;
                case "2":
                    allErrors.clear();
                    WarehouseDataHolder.getInstance().getData().clear();
                    performImports(directoryPath);
                    displayReport();
                    break;
                case "3":
                    UnloadWagons();
                    break;
                case "4":
                    performDispatch(scanner);
                    break;
                case "5":
                    performRelocate(scanner);
                    break;
                case "6":
                    System.out.println("Exiting program. Goodbye!");
                    scanner.close();
                    System.exit(0);
                    break;
                case "7":
                    planOrdersMenu(scanner); // US02
                    break;
                case "8":
                    runPickingFlow(scanner); // US03
                    break;
                case "9":
                    runPickPathSequencing(scanner); // US04
                    break;
                case "10":
                    processReturns();
                    break;

                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 9.");
            }

        }
    }

    private static String getDirectoryPath(String[] args, Scanner scanner) {
        if (args.length > 0) {
            Path argPath = Paths.get(args[0]).toAbsolutePath();
            if (Files.isDirectory(argPath)) {
                System.out.println("Using directory from arguments: " + argPath);
                return argPath.toString();
            } else {
                System.out.println("Invalid argument path: " + argPath);
            }
        }

        Path relativeDir = Paths.get(System.getProperty("user.dir"), "warehouse", "Cargo Handling").toAbsolutePath();
        if (Files.isDirectory(relativeDir)) {
            System.out.println("Using project-relative path: " + relativeDir);
            return relativeDir.toString();
        }

        // Fallback — ask manually if not found
        String path;
        while (true) {
            System.out.println("No directory path found automatically.");
            System.out.println("Current working directory: " + Paths.get(".").toAbsolutePath());
            System.out.print("Please enter the full path to the 'Cargo Handling' directory " +
                    "(e.g., /home/user/sem3-pi-25-26-033-repo/warehouse/Cargo Handling or " +
                    "C:\\Users\\user\\sem3-pi-25-26-033-repo\\warehouse\\Cargo Handling): ");
            path = scanner.nextLine().trim();

            if (!path.isEmpty()) {
                Path dir = Paths.get(path).toAbsolutePath();
                if (Files.isDirectory(dir)) {
                    System.out.println("Using provided path: " + dir);
                    return dir.toString();
                } else {
                    System.out.println("Invalid directory: " + dir + ". Please try again.");
                }
            } else {
                System.out.println("Path cannot be empty. Please try again.");
            }
        }
    }

    private static void performImports(String directoryPath) {
        WarehouseImporter importer = new WarehouseImporter();
        try {
            List<String> errors = importer.importAll(directoryPath);
            allErrors.addAll(errors); // Sync errors with allErrors
        } catch (IOException e) {
            allErrors.add("ERROR: Import failed: " + e.getMessage());
        }
    }

    private static void UnloadWagons () {
        WarehouseOperations ops = new WarehouseOperations();
        ops.unloadWagons();

        System.out.println("\n=== Bay state after unload ===");
        for (Bay bay : data.getBays()) {
            System.out.println("Bay " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): " + bay.getBoxIds()
                    + " [SKU=" + bay.getSku() + "]");
        }
    }

    private static void displayReport() {
        WarehouseData data = WarehouseDataHolder.getInstance().getData();
        System.out.println("\n=== Import Report ===");
        System.out.println("Date: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        System.out.println("Total Items Imported:");
        System.out.println("  Items: " + data.getItems().size());
        System.out.println("  Bays: " + data.getBays().size());
        System.out.println("  Wagons: " + data.getWagons().size());
        System.out.println("  Orders: " + data.getOrders().size());
        System.out.println("  Returns: " + data.getReturns().size());
        System.out.println("Total Errors: " + allErrors.size());
        if (!allErrors.isEmpty()) {
            System.out.println("Error Details:");
            for (String error : allErrors) {
                System.out.println("  " + error);
            }
        } else {
            System.out.println("No errors encountered.");
        }
        System.out.println("====================\n");
    }

    private static void performDispatch(Scanner scanner) {
        WarehouseOperations ops = new WarehouseOperations();

        System.out.print("Enter SKU to dispatch: ");
        String sku = scanner.nextLine().trim();

        System.out.print("Enter quantity to dispatch: ");
        int qty;
        try {
            qty = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Aborting dispatch.");
            return;
        }

        List<String> dispatched = ops.dispatch(sku, qty);
        if (dispatched.isEmpty()) {
            System.out.println("No boxes dispatched. Check SKU or stock.");
        } else {
            System.out.println("Dispatched boxes: " + dispatched);
        }

        System.out.println("\n=== Bay state after dispatch ===");
        for (Bay bay : data.getBays()) {
            System.out.println("bay " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): "
                    + bay.getBoxIds() + " [SKU=" + bay.getSku() + "]");
        }
    }

    private static void performRelocate(Scanner scanner) {
        WarehouseOperations ops = new WarehouseOperations();

        System.out.print("Enter Box ID to relocate: ");
        String boxId = scanner.nextLine().trim();

        System.out.print("Enter new aisle index: ");
        int newAisle;
        try {
            newAisle = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid aisle number.");
            return;
        }

        System.out.print("Enter new bay number: ");
        int newBay;
        try {
            newBay = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid bay number.");
            return;
        }

        boolean success = ops.relocateBox(boxId, newAisle, newBay);
        if (success) {
            System.out.println("Box " + boxId + " relocated successfully.");
        } else {
            System.out.println("Failed to relocate box " + boxId + ". Check identifiers.");
        }

        System.out.println("\n=== Bay state after relocate ===");
        for (Bay bay : data.getBays()) {
            System.out.println("bay " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): "
                    + bay.getBoxIds() + " [SKU=" + bay.getSku() + "]");
        }
    }

    private static void planOrdersMenu(Scanner scanner) {
        AllocationPlanner planner = new AllocationPlanner();

        planner.debugInventorySnapshot();
        System.out.print("Mode (strict/partial) [strict]: ");
        String modeStr = scanner.nextLine().trim();
        AllocationPlanner.Mode mode =
                "partial".equalsIgnoreCase(modeStr)
                        ? AllocationPlanner.Mode.PARTIAL
                        : AllocationPlanner.Mode.STRICT;

        AllocationPlanner.PlanResult res = planner.planAll(mode);

        System.out.println("\n=== Eligibility ===");
        res.eligibility.forEach(e -> System.out.println("  " + e));

        System.out.println("\n=== Allocation Plan ===");
        res.allocations.forEach(a -> System.out.println("  " + a));
    }

    /**
     * Helper to find the heaviest SKU unit weight among allocations.
     */
    private static double computeMaxUnitWeight(List<AllocationView> views, ToDoubleFunction<String> unitWeightFn) {
        double max = 0.0;
        for (AllocationView v : views) {
            double uw = unitWeightFn.applyAsDouble(v.sku());
            if (uw > max) max = uw;
        }
        return max;
    }

    // ==== (Picking Plans — compares FF, FFD and BFD) ====
    private static void runPickingFlow(Scanner scanner) {
        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);
        if (res.allocations == null || res.allocations.isEmpty()) {
            System.out.println("No allocations (US02) found. Run 'Plan Orders (US02)' first.");
            return;
        }

        System.out.print("Trolley capacity (kg): ");
        double capKg;
        try {
            capKg = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid capacity.");
            return;
        }

        System.out.print("Split policy (SPLIT/DEFER): ");
        SplitPolicy policy;
        try {
            policy = SplitPolicy.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (Exception e) {
            System.out.println("Invalid policy. Use SPLIT or DEFER.");
            return;
        }

        List<AllocationView> views = res.allocations.stream()
                .map(AllocationRowView::new)
                .map(a -> (AllocationView) a)
                .toList();

        WarehouseData wd = WarehouseDataHolder.getInstance().getData();
        ToDoubleFunction<String> unitWeightFn = sku -> {
            warehouse.model.Item item = wd.getItems().get(sku);
            if (item == null) throw new IllegalArgumentException("Unknown SKU: " + sku);
            return item.getUnitWeight();
        };

        // Capacity sanity hint (informative)
        double heaviest = computeMaxUnitWeight(views, unitWeightFn);
        if (capKg + 1e-9 < heaviest) {
            System.out.printf("Warning: trolley capacity (%s kg) < heaviest unit weight (%s kg).%n",
                    fmtKg(capKg), fmtKg(heaviest));
        }

        PickingPlanner pickingPlanner = new PickingPlanner();
        PackingHeuristic[] all = {
                PackingHeuristic.FF,
                PackingHeuristic.FFD,
                PackingHeuristic.BFD
        };

        for (PackingHeuristic heuristic : all) {
            System.out.printf("%n=== Picking Plan — %s / %s ===%n", heuristic, policy);
            try {
                PickingPlan plan = pickingPlanner.plan(views, unitWeightFn, capKg, heuristic, policy);
                printPickingPlan(plan, heuristic, policy);
                double totalWeight = 0.0;
                for (TrolleyBatch tb : plan.getTrolleys()) {
                    totalWeight += tb.getUsedKg();
                }
                int lowerBound = (int) Math.ceil(totalWeight / capKg);

                System.out.printf("%n[DEBUG] Total weight planned: %.2f kg%n", totalWeight);
                System.out.printf("[DEBUG] Theoretical lower bound (ceil(total/capacity)): %d%n", lowerBound);
                System.out.printf("[DEBUG] Actual trolleys used: %d%n", plan.getTrolleyCount());

                if (lowerBound == plan.getTrolleyCount()) {
                    System.out.println("[DEBUG] Optimal plan reached — all heuristics may coincide.");
                } else {
                    System.out.println("[DEBUG]  Non-optimal plan — some inefficiency exists.");
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                System.out.println("Unable to build picking plan: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
            }
        }
    }

    private static void printPickingPlan(PickingPlan plan, PackingHeuristic heuristic, SplitPolicy policy) {
        System.out.println("Heuristic: " + heuristic + " | Policy: " + policy);
        System.out.println("Trolleys: " + plan.getTrolleyCount());
        for (TrolleyBatch tb : plan.getTrolleys()) {
            System.out.printf("Trolley #%d  used=%.2f/%.2f kg  (%.0f%%)%n",
                    tb.getId(), tb.getUsedKg(), tb.getCapacityKg(), tb.utilisation() * 100.0);
            for (PickingLine pl : tb.getLines()) {
                System.out.printf("  Order %s  Line %d  SKU %s  box %s  A/B %d/%d  qty %d  weight=%.2f%n",
                        pl.getOrderId(), pl.getLineNo(), pl.getSku(), pl.getBoxId(),
                        pl.getAisle(), pl.getBay(), pl.getQty(), pl.getWeightKg());
            }
        }
    }

    // ====  (US04: Pick Path Sequencing) ====
    private static void runPickPathSequencing(Scanner scanner) {

        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);
        if (res.allocations == null || res.allocations.isEmpty()) {
            System.out.println("No allocations (US02) found. Run 'Plan Orders (US02)' first.");
            return;
        }

        // 2) Inputs for US03 (we reuse the packing step to get lines for US04)
        System.out.print("Trolley capacity (kg): ");
        double capKg;
        try {
            capKg = Double.parseDouble(scanner.nextLine().trim());
        } catch (Exception e) {
            System.out.println("Invalid capacity.");
            return;
        }

        System.out.print("Heuristic for packing (FF/FFD/BFD) [just to get US03 lines]: ");
        PackingHeuristic heuristic;
        try {
            heuristic = PackingHeuristic.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (Exception e) {
            System.out.println("Invalid heuristic. Use FF, FFD or BFD.");
            return;
        }

        System.out.print("Split policy (SPLIT/DEFER) [SPLIT]: ");
        SplitPolicy policy;
        try {
            String s = scanner.nextLine().trim();
            policy = s.isEmpty() ? SplitPolicy.SPLIT : SplitPolicy.valueOf(s.toUpperCase());
        } catch (Exception e) {
            System.out.println("Invalid policy. Use SPLIT or DEFER.");
            return;
        }

        // Optional: limit verbose output
        System.out.print("Max trolleys to display [20, 0=all]: ");
        int maxToShow;
        try {
            String s = scanner.nextLine().trim();
            maxToShow = (s.isEmpty() ? 20 : Integer.parseInt(s));
            if (maxToShow < 0) maxToShow = 20;
        } catch (Exception e) {
            maxToShow = 20;
        }

        // 3) Views for US03
        List<AllocationView> views = res.allocations.stream()
                .map(AllocationRowView::new)
                .map(a -> (AllocationView) a)
                .toList();

        // Function to get unitWeight by SKU
        WarehouseData wd = WarehouseDataHolder.getInstance().getData();
        ToDoubleFunction<String> unitWeightFn = sku -> {
            warehouse.model.Item item = wd.getItems().get(sku);
            if (item == null) throw new IllegalArgumentException("Unknown SKU: " + sku);
            return item.getUnitWeight();
        };

        // Optional warning if user capacity < heaviest unit
        double heaviest = wd.getItems().values().stream()
                .mapToDouble(warehouse.model.Item::getUnitWeight)
                .max().orElse(0.0);
        if (capKg < heaviest) {
            System.out.printf("Warning: trolley capacity (%s kg) < heaviest unit weight (%s kg).%n",
                    fmtKg(capKg), fmtKg(heaviest));
            System.out.println("Sequencing may be incomplete. Increase trolley capacity if needed.");
        }

        // 4) Build a picking plan (US03). If impossible, do not crash.
        PickingPlanner pickingPlanner = new PickingPlanner();
        PickingPlan plan;
        try {
            plan = pickingPlanner.plan(views, unitWeightFn, capKg, heuristic, policy);
        } catch (IllegalStateException ex) {
            System.out.println("Unable to build picking plan for US04: " + ex.getMessage());
            System.out.println("Tip: Increase trolley capacity or change heuristic/policy.");
            return;
        } catch (Exception ex) {
            System.out.println("Unexpected error while building picking plan: " + ex.getMessage());
            return;
        }

        System.out.println("\n=== US04: Pick Path Sequencing ===");

        // 5) Sequence each trolley with two strategies and aggregate totals
        warehouse.routing.PickPathPlanner pathPlanner = new warehouse.routing.PickPathPlanner();

        long ascTotal = 0L;
        long nnTotal  = 0L;
        int ascCount  = 0;
        int nnCount   = 0;

        int shown = 0;
        int totalTrolleys = plan.getTrolleyCount();

        for (TrolleyBatch tb : plan.getTrolleys()) {
            try {
                // Compute both path strategies
                warehouse.routing.PickPathResult ascRes =
                        pathPlanner.planForTrolley(tb, warehouse.routing.PathStrategy.ASCENDING_SWEEP);
                warehouse.routing.PickPathResult nnRes  =
                        pathPlanner.planForTrolley(tb, warehouse.routing.PathStrategy.NEAREST_NEIGHBOUR);

                int ascDist = ascRes.totalDistance();
                int nnDist  = nnRes.totalDistance();

                ascTotal += ascDist; ascCount++;
                nnTotal  += nnDist;  nnCount++;

                boolean printThis = (maxToShow == 0) || (shown < maxToShow);
                if (printThis) {
                    System.out.printf("%nTrolley #%d  used=%.2f/%.2f kg  (%.0f%%)%n",
                            tb.getId(), tb.getUsedKg(), tb.getCapacityKg(), tb.utilisation() * 100.0);

                    System.out.printf("  Strategy: ASCENDING_SWEEP  TotalDistance=%d%n", ascDist);
                    System.out.print("  Path: ");
                    printPath(ascRes.orderedStops());

                    System.out.printf("  Strategy: NEAREST_NEIGHBOUR  TotalDistance=%d%n", nnDist);
                    System.out.print("  Path: ");
                    printPath(nnRes.orderedStops());

                    shown++;
                }
            } catch (Exception e) {
                System.out.println("Error sequencing trolley #" + tb.getId() + ": " + e.getMessage());
            }
        }

        if (maxToShow > 0 && totalTrolleys > shown) {
            System.out.printf("%n... and %d more trolleys omitted (showing %d of %d).%n",
                    (totalTrolleys - shown), shown, totalTrolleys);
        }

        // 6) Summary & winner
        System.out.println();
        System.out.println("=== US04 Summary ===");
        System.out.printf("Trolleys planned: %d%n", totalTrolleys);

        double ascAvg = (ascCount > 0) ? (ascTotal * 1.0 / ascCount) : 0.0;
        double nnAvg  = (nnCount  > 0) ? (nnTotal  * 1.0 / nnCount ) : 0.0;

        System.out.printf("ASCENDING_SWEEP   total distance = %d  | avg per trolley = %.2f%n", ascTotal, ascAvg);
        System.out.printf("NEAREST_NEIGHBOUR total distance = %d  | avg per trolley = %.2f%n", nnTotal,  nnAvg);

        String winner;
        if (ascTotal < nnTotal)       winner = "ASCENDING_SWEEP";
        else if (nnTotal < ascTotal)  winner = "NEAREST_NEIGHBOUR";
        else                          winner = "TIE";

        System.out.printf("Winner (lower total distance): %s%n%n", winner);
    }

    /**
     * Helper to print compact stop sequences like (aisle,bay)xN -> ...
     */
    private static void printPath(List<warehouse.routing.PickStop> stops) {
        if (stops == null || stops.isEmpty()) {
            System.out.println("(no stops)");
            return;
        }
        int repeat = 1;
        for (int i = 0; i < stops.size(); i++) {
            warehouse.routing.PickStop cur = stops.get(i);
            warehouse.routing.PickStop next = (i + 1 < stops.size()) ? stops.get(i + 1) : null;

            int curA = cur.coordinate().aisle();
            int curB = cur.coordinate().bay();

            if (next != null
                    && curA == next.coordinate().aisle()
                    && curB == next.coordinate().bay()) {
                repeat++;
            } else {
                System.out.printf("(%d,%d) x%d", curA, curB, repeat);
                if (i < stops.size() - 1) System.out.print(" -> ");
                repeat = 1;
            }
        }
        System.out.println();
    }

    // ==== US05: Process Returns ====
    private static void processReturns() {
        System.out.println("\n=== Processing Returns (US05) ===");

        try {
            // Create quarantine queue
            warehouse.planning.QuarantineQueue queue = new warehouse.planning.QuarantineQueue();

            if (data.getReturns() == null || data.getReturns().isEmpty()) {
                System.out.println(" No returns to process.");
                return;
            }

            for (warehouse.model.ReturnItem r : data.getReturns()) {
                if (r != null) queue.add(r);
            }

            // Create the AuditLogger (may throw IOException)
            warehouse.importer.AuditLogger auditLogger;
            try {
                auditLogger = new warehouse.importer.AuditLogger();

            } catch (Exception e) {
                System.err.println(" Could not create AuditLogger: " + e.getMessage());
                return;
            }

            // Create inserter (function that simulates restock in inventory)
            warehouse.util.InventoryInserter inserter = new warehouse.util.InventoryInserter() {
                @Override
                public void insertBox(warehouse.model.Box box) throws Exception {

                }
            };


            // Create core services
            warehouse.planning.RestockService restockService =
                    new warehouse.planning.RestockService(inserter);

            warehouse.planning.InspectionService inspectionService =
                    new warehouse.planning.InspectionService(queue, restockService, auditLogger);

            inspectionService.processAll();

            System.out.println(" All returns processed successfully. Log written to audit.log");

        } catch (Throwable t) {
            System.err.println(" Error processing returns: " +
                    t.getClass().getSimpleName() + " - " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

}
