package warehouse.Mappers;

import warehouse.Domain.Order;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Maps CSV rows to Order objects.
 */
public class OrderCsvMapper implements CsvMapper<Order> {
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

  @Override
  public Order map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {
    if (columns.length != 3) {
      errors.add(new ValidationError(fileName, lineNumber, "Expected 3 columns, found " + columns.length));
      return null;
    }
    try {
      String orderId = columns[0];
      LocalDate dueDate = LocalDate.parse(columns[1].split("T")[0], DATE_FORMATTER);
      String priority = columns[2];

      // Basic validations
      if (orderId == null || orderId.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Order ID cannot be empty"));
        return null;
      }
      if (priority == null || priority.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Priority cannot be empty"));
        return null;
      }

      return new Order(orderId, dueDate, priority);
    } catch (Exception e) {
      errors.add(new ValidationError(fileName, lineNumber, "Invalid date or format: " + e.getMessage()));
      return null;
    }
  }
}