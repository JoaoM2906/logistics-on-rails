package warehouse.Mappers;

import warehouse.Domain.Wagon;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Maps CSV rows to Wagon objects.
 */
public class WagonCsvMapper implements CsvMapper<Wagon> {
  private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

  @Override
  public Wagon map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {
    if (columns.length != 6) {
      errors.add(new ValidationError(fileName, lineNumber, "Expected 6 columns, found " + columns.length));
      return null;
    }
    try {
      String wagonId = columns[0];
      String boxId = columns[1];
      String sku = columns[2];
      int quantity = Integer.parseInt(columns[3]);
      String expiryDateStr = columns[4];
      LocalDate expiryDate = expiryDateStr.isEmpty() ? null : LocalDate.parse(expiryDateStr);
      Instant receivedAt = LocalDateTime.parse(columns[5], TIMESTAMP_FORMATTER).atZone(ZoneOffset.UTC).toInstant();

      // Basic validations
      if (wagonId == null || wagonId.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Wagon ID cannot be empty"));
        return null;
      }
      if (boxId == null || boxId.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Box ID cannot be empty"));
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

      return new Wagon(wagonId, boxId, sku, quantity, expiryDate, receivedAt);
    } catch (Exception e) {
      errors.add(new ValidationError(fileName, lineNumber, "Invalid format: " + e.getMessage()));
      return null;
    }
  }
}