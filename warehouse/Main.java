package warehouse;

import warehouse.importer.WarehouseImporter;
import warehouse.model.Bay;
import warehouse.util.WarehouseData;
import warehouse.util.WarehouseDataHolder;
import warehouse.util.WarehouseOperations;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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
            System.out.print("Enter choice (1-6): ");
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
                case "7":
                    planOrdersMenu(scanner);
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1, 2, 3 or 4.");
            }

        }
    }

    private static String getDirectoryPath(String[] args, Scanner scanner) {
        if (args.length > 0) {
            return args[0]; // Use first command-line argument as directory path
        }

        String path;
        while (true) {
            System.out.println("No directory path provided via arguments.");
            System.out.println("Current working directory: " + Paths.get(".").toAbsolutePath());
            System.out.print("Please enter the full path to the 'Cargo Handling' directory " +
                    "(e.g., /home/user/-sem3-pi-25-26-033-repo/Cargo Handling or C:\\Users\\user\\-sem3-pi-25-26-033-repo\\Cargo Handling): ");
            path = scanner.nextLine().trim();
            if (!path.isEmpty()) {
                Path dir = Paths.get(path).toAbsolutePath();
                if (Files.isDirectory(dir)) {
                    break;
                } else {
                    System.out.println("Invalid directory: " + dir + ". Please try again.");
                }
            } else {
                System.out.println("Path cannot be empty. Please try again.");
            }
        }
        return path;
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
        for (
                Bay bay : data.getBays()) {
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

    private static void planOrdersMenu(Scanner scanner) {
        warehouse.planning.AllocationPlanner planner = new warehouse.planning.AllocationPlanner();

        planner.debugInventorySnapshot();
        System.out.print("Mode (strict/partial) [strict]: ");
        String modeStr = scanner.nextLine().trim();
        warehouse.planning.AllocationPlanner.Mode mode =
                "partial".equalsIgnoreCase(modeStr)
                        ? warehouse.planning.AllocationPlanner.Mode.PARTIAL
                        : warehouse.planning.AllocationPlanner.Mode.STRICT;

        warehouse.planning.AllocationPlanner.PlanResult res = planner.planAll(mode);

        System.out.println("\n=== Eligibility ===");
        res.eligibility.forEach(e -> System.out.println("  " + e));

        System.out.println("\n=== Allocation Plan ===");
        res.allocations.forEach(a -> System.out.println("  " + a));
    }




}