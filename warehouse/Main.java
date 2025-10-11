package warehouse;

import warehouse.importer.WarehouseImporter;
import warehouse.util.WarehouseData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

/**
 * Main class to run the warehouse import with configurable directory path.
 */
public class Main {
    public static void main(String[] args) {
        String directoryPath = getDirectoryPath(args);
        WarehouseImporter importer = new WarehouseImporter();
        try {
            List<String> errors = importer.importAll(directoryPath);
            WarehouseData data = importer.getData();
            if (errors.isEmpty()) {
                System.out.println("Import successful.");
                System.out.println("Items: " + data.getItems().size());
                System.out.println("Bays: " + data.getBays().size());
                System.out.println("Wagons: " + data.getWagons().size());
                System.out.println("Orders: " + data.getOrders().size());
                System.out.println("Returns: " + data.getReturns().size());
            } else {
                System.out.println("Import completed with errors:");
                errors.forEach(System.out::println);
            }
        } catch (IOException e) {
            System.err.println("Import failed: " + e.getMessage());
        }
    }

    private static String getDirectoryPath(String[] args) {
        if (args.length > 0) {
            return args[0]; // Use first command-line argument as directory path
        }

        Scanner scanner = new Scanner(System.in);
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
        scanner.close();
        return path;
    }
}