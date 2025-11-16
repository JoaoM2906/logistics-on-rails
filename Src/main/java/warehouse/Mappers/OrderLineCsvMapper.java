package warehouse.Mappers;

import warehouse.Domain.OrderLine;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

import java.util.List;

/**
 * Maps CSV rows to OrderLine objects.
 */
public class OrderLineCsvMapper implements CsvMapper<OrderLine> {
  @Override
  public OrderLine map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {
    if (columns.length != 4) {
      errors.add(new ValidationError(fileName, lineNumber, "Expected 4 columns, found " + columns.length));
      return null;
    }
    try {
      String orderId = columns[0];
      int lineNo = Integer.parseInt(columns[1]);
      String sku = columns[2];
      int quantity = Integer.parseInt(columns[3]);

      // Basic validations
      if (orderId == null || orderId.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Order ID cannot be empty"));
        return null;
      }
      if (sku == null || sku.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "SKU cannot be empty"));
        return null;
      }
      if (lineNo < 1 || quantity < 1) {
        errors.add(new ValidationError(fileName, lineNumber, "Line number and quantity must be positive"));
        return null;
      }

      return new OrderLine(orderId, lineNo, sku, quantity);
    } catch (NumberFormatException e) {
      errors.add(new ValidationError(fileName, lineNumber, "Invalid number format: " + e.getMessage()));
      return null;
    }
  }
}