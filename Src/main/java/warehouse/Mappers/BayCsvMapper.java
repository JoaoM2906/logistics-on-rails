package warehouse.Mappers;

import warehouse.Domain.Bay;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

import java.util.List;

/**
 * Maps CSV rows to Bay objects.
 */
public class BayCsvMapper implements CsvMapper<Bay> {
  @Override
  public Bay map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {
    if (columns.length != 4) {
      errors.add(new ValidationError(fileName, lineNumber, "Expected 4 columns, found " + columns.length));
      return null;
    }
    try {
      String warehouseId = columns[0];
      int aisleIndex = Integer.parseInt(columns[1]);
      int bayNumber = Integer.parseInt(columns[2]);
      int capacityBoxes = Integer.parseInt(columns[3]);

      // Basic validations
      if (warehouseId == null || warehouseId.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "Warehouse ID cannot be empty"));
        return null;
      }
      if (aisleIndex < 1 || bayNumber < 1 || capacityBoxes < 0) {
        errors.add(new ValidationError(fileName, lineNumber, "Aisle index, bay number must be positive; capacity cannot be negative"));
        return null;
      }

      return new Bay(warehouseId, aisleIndex, bayNumber, capacityBoxes);
    } catch (NumberFormatException e) {
      errors.add(new ValidationError(fileName, lineNumber, "Invalid number format: " + e.getMessage()));
      return null;
    }
  }
}