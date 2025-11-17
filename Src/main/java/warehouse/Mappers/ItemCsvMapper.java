package warehouse.Mappers;

import warehouse.Domain.Item;
import warehouse.Infrastructure.CsvMapper;
import warehouse.Infrastructure.ValidationError;

import java.util.List;

/**
 * Maps CSV rows to Item objects.
 */
public class ItemCsvMapper implements CsvMapper<Item> {
  @Override
  public Item map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName) {
    if (columns.length != 6) {
      errors.add(new ValidationError(fileName, lineNumber, "Expected 6 columns, found " + columns.length));
      return null;
    }
    try {
      String sku = columns[0];
      String name = columns[1];
      String category = columns[2];
      String unit = columns[3];
      double volume = Double.parseDouble(columns[4]);
      double unitWeight = Double.parseDouble(columns[5]);

      // Basic validations
      if (sku == null || sku.isEmpty()) {
        errors.add(new ValidationError(fileName, lineNumber, "SKU cannot be empty"));
        return null;
      }
      if (volume < 0 || unitWeight < 0) {
        errors.add(new ValidationError(fileName, lineNumber, "Volume and unitWeight must be non-negative"));
        return null;
      }

      return new Item(sku, name, category, unit, volume, unitWeight);
    } catch (NumberFormatException e) {
      errors.add(new ValidationError(fileName, lineNumber, "Invalid number format: " + e.getMessage()));
      return null;
    }
  }
}