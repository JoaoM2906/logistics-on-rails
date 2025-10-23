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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.ToDoubleFunction;

/**
 * Main class to run the warehouse import with configurable directory path and persistent interaction.
 */
public class Main {

    private static List<String> allErrors = new ArrayList<>();

    static WarehouseData data = WarehouseDataHolder.getInstance().getData();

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
            System.out.print("Enter choice (1-8): ");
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
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 8.");
            }

        }
    }

    private static String getDirectoryPath(String[] args, Scanner scanner) {
        // 1️⃣ Se foi passado um argumento (por exemplo via IntelliJ ou linha de comandos)
        if (args.length > 0) {
            Path argPath = Paths.get(args[0]).toAbsolutePath();
            if (Files.isDirectory(argPath)) {
                System.out.println("Using directory from arguments: " + argPath);
                return argPath.toString();
            } else {
                System.out.println("Invalid argument path: " + argPath);
            }
        }

        // 2️⃣ Caminho relativo padrão (funciona em qualquer PC se a estrutura for a mesma)
        Path relativeDir = Paths.get(System.getProperty("user.dir"), "warehouse", "Cargo Handling").toAbsolutePath();
        if (Files.isDirectory(relativeDir)) {
            System.out.println("Using project-relative path: " + relativeDir);
            return relativeDir.toString();
        }

        // 3️⃣ Fallback — pedir manualmente se não encontrar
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

        // Executar unload
        WarehouseOperations ops = new WarehouseOperations();
        ops.unloadWagons();

        // Mostrar estado final das baias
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

        // Mostrar estado atualizado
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

        // Mostrar estado atualizado
        System.out.println("\n=== Bay state after relocate ===");
        for (Bay bay : data.getBays()) {
            System.out.println("bay " + bay.getBayNumber() + " (" + bay.getAisleIndex() + "): "
                    + bay.getBoxIds() + " [SKU=" + bay.getSku() + "]");
        }
    }

    // ==== US02 (como já tinhas) ====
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

    // ====  (Picking Plans) ====
    private static void runPickingFlow(Scanner scanner) {
        // 1) Gerar allocations a partir do US02 (o picking trabalha sobre isto)
        AllocationPlanner planner = new AllocationPlanner();
        AllocationPlanner.PlanResult res = planner.planAll(AllocationPlanner.Mode.STRICT);
        if (res.allocations == null || res.allocations.isEmpty()) {
            System.out.println("No allocations (US02) found. Run 'Plan Orders (US02)' first.");
            return;
        }

        // Inputs para US03
        System.out.print("Trolley capacity (kg): ");
        double capKg;
        try {
            capKg = Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid capacity.");
            return;
        }

        System.out.print("Heuristic (FF/FFD/BFD): ");
        PackingHeuristic heuristic;
        try {
            heuristic = PackingHeuristic.valueOf(scanner.nextLine().trim().toUpperCase());
        } catch (Exception e) {
            System.out.println("Invalid heuristic. Use FF, FFD or BFD.");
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

        // Adaptar allocations -> AllocationView (para o planner)
        List<AllocationView> views = res.allocations.stream()
                .map(AllocationRowView::new)  // wrapper que chama os getters do teu AllocationRow
                .map(a -> (AllocationView) a)
                .toList();

        // Função para obter unitWeight por SKU
        WarehouseData wd = WarehouseDataHolder.getInstance().getData();
        ToDoubleFunction<String> unitWeightFn = sku -> {
            warehouse.model.Item item = wd.getItems().get(sku);  // <- usa o Map
            if (item == null) {
                throw new IllegalArgumentException("Unknown SKU: " + sku);
            }
            return item.getUnitWeight(); // <- a tua Item tem este getter
        };

        // Executar planner US03
        PickingPlanner pickingPlanner = new PickingPlanner();
        PickingPlan plan = pickingPlanner.plan(views, unitWeightFn, capKg, heuristic, policy);

        // 6) Imprimir resultados
        System.out.println("\n=== Picking Plan ===");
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
}
