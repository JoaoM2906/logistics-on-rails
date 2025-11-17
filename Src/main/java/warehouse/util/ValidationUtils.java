//package warehouse.util;
//
//import warehouse.Domain.Item;
//import java.time.Instant;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.ZoneOffset;
//import java.time.format.DateTimeFormatter;
//import java.util.List;
//
///**
// * Utility class for validation tasks.
// */
//public class ValidationUtils {
//
//    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
//    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
//
//    public static boolean validateFieldCount(String[] fields, int expected, int lineNum, String filePath, List<String> errors) {
//        if (fields.length != expected) {
//            errors.add(String.format("ERROR: File '%s', Line %d: Incorrect number of fields. Expected %d, got %d.", filePath, lineNum, expected, fields.length));
//            return false;
//        }
//        return true;
//    }
//    public static boolean validateExpiryForGroceries(
//            String sku, LocalDate expiryDate,
//            String context, int lineNum, String filePath, List<String> errors) {
//
//        // Lookup item by SKU
//        Item item = WarehouseDataHolder.getInstance().getData().getItems().get(sku);
//        String category = (item != null && item.getCategory() != null)
//                ? item.getCategory().trim() : "";
//
//        // Check the rule: groceries must have expiry date
//        if ("groceries".equalsIgnoreCase(category) && expiryDate == null) {
//            errors.add(String.format(
//                    "ERROR: File '%s', Line %d: Missing expiryDate for groceries SKU '%s' (%s).",
//                    filePath, lineNum, sku, context));
//            return false;
//        }
//        return true;
//    }
//
//    public static Integer parsePositiveInteger(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
//        try {
//            int num = Integer.parseInt(value.trim());
//            if (num <= 0) {
//                errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be positive integer.", filePath, lineNum, fieldName, value));
//                return null;
//            }
//            return num;
//        } catch (NumberFormatException e) {
//            errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be integer.", filePath, lineNum, fieldName, value));
//            return null;
//        }
//    }
//
//    public static Double parsePositiveDouble(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
//        try {
//            double num = Double.parseDouble(value.trim());
//            if (num <= 0) {
//                errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be positive number.", filePath, lineNum, fieldName, value));
//                return null;
//            }
//            return num;
//        } catch (NumberFormatException e) {
//            errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Must be number.", filePath, lineNum, fieldName, value));
//            return null;
//        }
//    }
//
//    public static LocalDate parseOptionalDate(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
//        if (value == null || value.trim().isEmpty()) {
//            return null; // optional, no error when empty
//        }
//        try {
//            return LocalDate.parse(value.trim(), DATE_FORMATTER);
//        } catch (Exception e) {
//            errors.add(String.format(
//                    "ERROR: File '%s', Line %d: Invalid %s '%s'. Expected YYYY-MM-DD.",
//                    filePath, lineNum, fieldName, value));
//            return null;
//        }
//    }
//
//
//    public static Instant parseTimestamp(String value, String fieldName, int lineNum, String filePath, List<String> errors) {
//        if (value == null || value.trim().isEmpty()) {
//            errors.add(String.format("ERROR: File '%s', Line %d: Missing %s. Expected ISO timestamp.", filePath, lineNum, fieldName));
//            return null;
//        }
//        try {
//            LocalDateTime localDateTime = LocalDateTime.parse(value.trim(), TIMESTAMP_FORMATTER);
//            return localDateTime.toInstant(ZoneOffset.UTC);
//        } catch (Exception e) {
//            errors.add(String.format("ERROR: File '%s', Line %d: Invalid %s '%s'. Expected ISO timestamp (e.g., YYYY-MM-DDTHH:MM:SS).",
//                    filePath, lineNum, fieldName, value));
//            return null;
//        }
//    }
//
//    public static boolean validateSku(String sku, String context, int lineNum, String filePath, List<String> errors) {
//        if (sku == null || sku.trim().isEmpty()) {
//            errors.add(String.format("ERROR: File '%s', Line %d: Missing SKU in context '%s'.", filePath, lineNum, context));
//            return false;
//        }
//        if (!WarehouseDataHolder.getInstance().getData().isKnownSku(sku.trim())) {
//            errors.add(String.format("ERROR: File '%s', Line %d: SKU '%s' not found in items.csv. Record for %s was skipped.", filePath, lineNum, sku, context));
//            return false;
//        }
//        return true;
//    }
//}