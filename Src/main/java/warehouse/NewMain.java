//package warehouse;
//
//import warehouse.Application.DataImporter;
//import warehouse.Domain.Bay;
//import warehouse.Domain.Item;
//import warehouse.Domain.Order;
//import warehouse.Domain.OrderLine;
//import warehouse.Domain.ReturnItem;
//import warehouse.Domain.Wagon;
//import warehouse.Infrastructure.DataHolder;
//import warehouse.Infrastructure.ValidationError;
//import warehouse.Mappers.*;
//
//import java.io.IOException;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Scanner;
//
///**
// * Main application class for the warehouse CSV import system.
// */
//public class NewMain {
//  /**
//   * Entry point for the application.
//   *
//   * @param args command-line arguments (not used)
//   */
//  public static void main(String[] args) {
//    // Prompt for Cargo Handling directory path
//    Scanner scanner = new Scanner(System.in);
//    System.out.println("Please enter the full path to the 'Cargo Handling' directory (e.g., /home/user/sem3-pi-25-26-033-repo/Src.main.warehouse/Cargo Handling or C:\\Users\\user\\sem3-pi-25-26-033-repo\\Src.main.warehouse\\Cargo Handling):");
//    String cargoHandlingPath = scanner.nextLine().trim();
//    System.out.println("Using provided path: " + cargoHandlingPath);
//
//    // Initialize data holder and importer
//    DataHolder dataHolder = new DataHolder();
//    DataImporter importer = new DataImporter(dataHolder);
//
//    // Import all CSV files with error handling
//    try {
//      importer.importData(cargoHandlingPath + "/items.csv", new ItemCsvMapper(), ",", "items");
//    } catch (IOException e) {
//      System.err.println("Failed to import items.csv: " + e.getMessage());
//    }
//
//    try {
//      importer.importData(cargoHandlingPath + "/bays.csv", new BayCsvMapper(), ";", "bays");
//    } catch (IOException e) {
//      System.err.println("Failed to import bays.csv: " + e.getMessage());
//    }
//
//    try {
//      importer.importData(cargoHandlingPath + "/order_lines.csv", new OrderLineCsvMapper(), ",", "order_lines");
//    } catch (IOException e) {
//      System.err.println("Failed to import order_lines.csv: " + e.getMessage());
//    }
//
//    try {
//      importer.importData(cargoHandlingPath + "/orders.csv", new OrderCsvMapper(), ",", "orders");
//    } catch (IOException e) {
//      System.err.println("Failed to import orders.csv: " + e.getMessage());
//    }
//
//    try {
//      importer.importData(cargoHandlingPath + "/returns.csv", new ReturnItemCsvMapper(), ",", "returns");
//    } catch (IOException e) {
//      System.err.println("Failed to import returns.csv: " + e.getMessage());
//    }
//
//    try {
//      importer.importData(cargoHandlingPath + "/wagons.csv", new WagonCsvMapper(), ",", "wagons");
//    } catch (IOException e) {
//      System.err.println("Failed to import wagons.csv: " + e.getMessage());
//    }
//
//    // Validate groceries expiry date
//    importer.validateGroceriesExpiryDate();
//
//    // Link order lines to orders
//    importer.linkOrderLines();
//
//    // Access data
//    List<Item> items = dataHolder.getData("items");
//    List<Bay> bays = dataHolder.getData("bays");
//    List<Order> orders = dataHolder.getData("orders");
//    List<OrderLine> orderLines = dataHolder.getData("order_lines");
//    List<ReturnItem> returns = dataHolder.getData("returns");
//    List<Wagon> wagons = dataHolder.getData("wagons");
//    List<ValidationError> errors = dataHolder.getErrors();
//
//    // Generate import report
//    System.out.println("=== Import Report ===");
//    System.out.println("Date: " + LocalDateTime.now());
//    System.out.println("Total Items Imported:");
//    System.out.println("  Items: " + (items != null ? items.size() : 0));
//    System.out.println("  Bays: " + (bays != null ? bays.size() : 0));
//    System.out.println("  Wagons: " + (wagons != null ? wagons.size() : 0));
//    System.out.println("  Orders: " + (orders != null ? orders.size() : 0));
//    System.out.println("  Returns: " + (returns != null ? returns.size() : 0));
//    System.out.println("Total Errors: " + errors.size());
//    System.out.println("Error Details:");
//    for (ValidationError error : errors) {
//      System.out.println("  " + error.getMessage());
//    }
//    System.out.println("====================");
//  }
//}