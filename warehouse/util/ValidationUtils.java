package warehouse.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Utility class for validation tasks.
 */
public final class ValidationUtils {
    private ValidationUtils() {}

    public static boolean validateFieldCount(String[] fields, int expected, int lineNum, String filePath, List<String> errors) {
        if (fields.length != expected) {
            errors.add(String.format("ERROR: File '%s', Line %d: Incorrect number of fields. Expected %d, got %d.", filePath, lineNum, expected, fields.length));
            return false;
        }
        return true;
    }

    public static Integer parsePositiveInteger(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
        try {
            int num = Integer.parseInt(value.trim());
            if (num <= 0) {
                errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be positive integer.", filePath, lineNum, fieldName, value));
                return null;
            }
            return num;
        } catch (NumberFormatException e) {
            errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be integer.", filePath, lineNum, fieldName, value));
            return null;
        }
    }

    public static Double parsePositiveDouble(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
        try {
            double num = Double.parseDouble(value.trim());
            if (num <= 0) {
                errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be positive number.", filePath, lineNum, fieldName, value));
                return null;
            }
            return num;
        } catch (NumberFormatException e) {
            errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be number.", filePath, lineNum, fieldName, value));
            return null;
        }
    }

    public static LocalDate parseOptionalDate(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
        if (value.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(value.trim(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Expected ISO date (YYYY-MM-DD).", filePath, lineNum, fieldName, value));
            return null;
        }
    }

    public static Instant parseTimestamp(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
        if (value.trim().isEmpty()) {
            errors.add(String.format("ERROR: File '%s', Line %d: Mandatory field '%s' is missing.", filePath, lineNum, fieldName));
            return null;
        }
        try {
            return Instant.parse(value.trim());
        } catch (DateTimeParseException e) {
            errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Expected ISO timestamp.", filePath, lineNum, fieldName, value));
            return null;
        }
    }

    public static boolean validateSku(String sku, String context, int lineNum, String filePath, List<String> errors) {
        if (!WarehouseDataHolder.getInstance().getData().isKnownSku(sku)) {
            errors.add(String.format("ERROR: File '%s', Line %d: SKU '%s' not found in items.csv. Record for %s was skipped.", filePath, lineNum, sku, context));
            return false;
        }
        return true;
    }

}