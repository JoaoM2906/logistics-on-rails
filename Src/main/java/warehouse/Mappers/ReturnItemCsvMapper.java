package warehouse.Mappers;

import warehouse.Domain.ReturnItem;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Maps CSV rows to ReturnItem objects.
 */
public class ReturnItemCsvMapper implements CsvMapper<ReturnItem> {
  private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

  @Override
  public ReturnItem map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {
    if (columns.length != 6) {
      errors.add(new ValidationError(fileName, lineNumber, "Expected 6 columns, found " + columns.length));
      return null;
    }
    try {
      String returnId = columns[0];
      String sku = columns[1];
      int quantity = Integer.parseInt(columns[2]);
      String reason = columns[3];
      Instant timestamp = columns[4].isEmpty() ? null :
          LocalDateTime.parse(columns[4], TIMESTAMP_FORMATTER).atZone(ZoneOffset.UTC).toInstant();
      String expiryDateStr = columns[5];
      LocalDate expiryDate = expiryDateStr.isEmpty() ? null : LocalDate.parse(expiryDateStr);

      // Basic validations
      if (returnId == null || returnId.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Return ID cannot be empty"));
        return null;
      }
      if (sku == null || sku.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "SKU cannot be empty"));
        return null;
      }
      if (quantity < 1) {
        errors.add(new ValidationError(fileName, lineNumber, "Quantity must be positive"));
        return null;
      }
      if (reason == null || reason.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Reason cannot be empty"));
        return null;
      }

      return new ReturnItem(returnId, sku, quantity, reason, timestamp, expiryDate);
    } catch (Exception e) {
      errors.add(new ValidationError(fileName, lineNumber, "Invalid format: " + e.getMessage()));
      return null;
    }
  }
}