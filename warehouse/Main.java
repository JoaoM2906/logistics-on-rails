package warehouse;

import warehouse.importer.WarehouseImporter;
import warehouse.util.WarehouseData;
import warehouse.util.WarehouseDataHolder;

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
            System.out.println("3. Exit");
            System.out.print("Enter choice (1-3): ");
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
                    System.out.println("Exiting program. Goodbye!");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please enter 1, 2, or 3.");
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

}