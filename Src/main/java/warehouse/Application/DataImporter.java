package warehouse.Application;

import warehouse.Domain.*;
import warehouse.Mappers.*;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.CsvReader;
import warehouse.Infrastructure.DataHolder;
import warehouse.Infrastructure.ValidationError;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Imports and validates CSV files, storing data and errors in DataHolder.
 */
public class DataImporter {
  private final DataHolder dataHolder;
  private final Map<Object, Integer> lineNumbers; // Tracks CSV line numbers for error reporting

  /**
   * Constructs a DataImporter with the data store.
   *
   * @param dataHolder the generic data store
   */
  public DataImporter(DataHolder dataHolder) {
    this.dataHolder = dataHolder;
    this.lineNumbers = new HashMap<>();
  }

  /**
   * Imports all CSV files from the specified directory, validates data, and links order lines.
   *
   * @param cargoHandlingPath the directory containing CSV files
   * @throws IOException if file reading fails
   */
  public void importAllData(String cargoHandlingPath) throws IOException {
    // Clear existing data
    dataHolder.clear();

    // Import each CSV file
    importData(cargoHandlingPath + "/items.csv", new ItemCsvMapper(), ",", "items");
    importData(cargoHandlingPath + "/bays.csv", new BayCsvMapper(), ";", "bays");
    importData(cargoHandlingPath + "/order_lines.csv", new OrderLineCsvMapper(), ",", "order_lines");
    importData(cargoHandlingPath + "/orders.csv", new OrderCsvMapper(), ",", "orders");
    importData(cargoHandlingPath + "/returns.csv", new ReturnItemCsvMapper(), ",", "returns");
    importData(cargoHandlingPath + "/wagons.csv", new WagonCsvMapper(), ",", "wagons");

    // Validate groceries and link orders
    validateGroceriesExpiryDate();
    linkOrderLines();
  }

  /**
   * Imports data from a CSV file, storing it in DataHolder and tracking line numbers.
   *
   * @param filePath  the CSV file path
   * @param mapper    the mapper to convert CSV rows to objects
   * @param delimiter the CSV delimiter (e.g., "," or ";")
   * @param dataType  the type of data (e.g., "items")
   * @param <T>       the type of domain objects
   * @throws IOException if file reading fails
   */
  private <T> void importData(String filePath, CsvMapper<T> mapper, String delimiter, String dataType) throws IOException {
    // Read CSV file
    String fileName = filePath.substring(filePath.lastIndexOf('/') + 1);
    List<ValidationError> importErrors = new ArrayList<>();
    CsvReader<T> reader = new CsvReader<>(mapper, delimiter, fileName);
    List<T> items = reader.readCsv(filePath, importErrors);

    // Track line numbers for error reporting (line 2 is first data row)
    for (int i = 0; i < items.size(); i++) {
      lineNumbers.put(items.get(i), i + 2);
    }

    // Store items and errors in DataHolder
    dataHolder.addData(dataType, items);
    dataHolder.addErrors(importErrors);
  }

  /**
   * Validates that wagons and return items with "groceries" SKUs have an expiry date.
   * Invalid entries are removed, and errors are added to DataHolder.
   */
  private void validateGroceriesExpiryDate() {
    List<Item> items = dataHolder.getData("items");
    if (items == null) {
      return;
    }

    // Build map of SKU to category
    Map<String, String> itemCategories = new HashMap<>();
    for (Item item : items) {
      itemCategories.put(item.getSku().toLowerCase(), item.getCategory());
    }

    // Validate wagons
    List<Wagon> wagons = dataHolder.getData("wagons");
    if (wagons != null) {
      List<Wagon> validWagons = new ArrayList<>();
      List<ValidationError> wagonErrors = new ArrayList<>();
      for (Wagon wagon : wagons) {
        String sku = wagon.getSku() != null ? wagon.getSku().toLowerCase() : null;
        String category = sku != null ? itemCategories.get(sku) : null;
        if ("groceries".equalsIgnoreCase(category) && wagon.getExpiryDate() == null) {
          // Record error for missing expiry date
          int lineNumber = lineNumbers.getOrDefault(wagon, -1);
          String message = String.format(
              "Missing expiryDate for groceries SKU '%s' (wagonId %s, boxId %s).",
              wagon.getSku(), wagon.getWagonId(), wagon.getBoxId()
          );
          wagonErrors.add(new ValidationError("wagons.csv", lineNumber, message));
        } else {
          validWagons.add(wagon);
        }
      }
      dataHolder.addData("wagons", validWagons);
      dataHolder.addErrors(wagonErrors);
    }

    // Validate return items
    List<ReturnItem> returns = dataHolder.getData("returns");
    if (returns != null) {
      List<ReturnItem> validReturns = new ArrayList<>();
      List<ValidationError> returnErrors = new ArrayList<>();
      for (ReturnItem returnItem : returns) {
        String sku = returnItem.getSku() != null ? returnItem.getSku().toLowerCase() : null;
        String category = sku != null ? itemCategories.get(sku) : null;
        if ("groceries".equalsIgnoreCase(category) && returnItem.getExpiryDate() == null) {
          // Record error for missing expiry date
          int lineNumber = lineNumbers.getOrDefault(returnItem, -1);
          String message = String.format(
              "Missing expiryDate for groceries SKU '%s' (returnId %s).",
              returnItem.getSku(), returnItem.getReturnId()
          );
          returnErrors.add(new ValidationError("returns.csv", lineNumber, message));
        } else {
          validReturns.add(returnItem);
        }
      }
      dataHolder.addData("returns", validReturns);
      dataHolder.addErrors(returnErrors);
    }
  }

  /**
   * Links order lines to their corresponding orders.
   */
  private void linkOrderLines() {
    List<Order> orders = dataHolder.getData("orders");
    List<OrderLine> orderLines = dataHolder.getData("order_lines");
    if (orders == null || orderLines == null) {
      return;
    }

    // Build map of order ID to order
    Map<String, Order> orderMap = new HashMap<>();
    for (Order order : orders) {
      orderMap.put(order.getOrderId(), order);
    }

    // Link each order line to its order
    for (OrderLine line : orderLines) {
      Order order = orderMap.get(line.getOrderId());
      if (order != null) {
        order.addLine(line);
      }
    }

    // Clear temporary order lines
    dataHolder.addData("order_lines", new ArrayList<>());
  }
}