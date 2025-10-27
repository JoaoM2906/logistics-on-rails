package Src.warehouse.importer;

import Src.warehouse.model.ReturnItem;
import Src.warehouse.model.Item;                         // 🔸 add
import Src.warehouse.util.ValidationUtils;
import Src.warehouse.util.WarehouseData;
import Src.warehouse.util.WarehouseDataHolder;          // 🔸 add

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Imports returns from returns.csv.
 */
public class ReturnImporter extends AbstractCsvImporter<ReturnItem> {
    public ReturnImporter() {
        super("returns.csv", new ReturnValidator());
    }

    @Override
    protected final void addToData(ReturnItem returnItem, WarehouseData data) {
        data.addReturn(returnItem);
    }

    @Override
    protected final String normalizeDateTime(String dateTimeStr) {
        return dateTimeStr; // Pass through for Instant parsing
    }
}

class ReturnValidator implements Validator<ReturnItem>, AbstractCsvImporterValidator<ReturnItem> {
    private AbstractCsvImporter<ReturnItem> importer;

    @Override
    public final void setImporter(AbstractCsvImporter<ReturnItem> importer) {
        this.importer = importer;
    }

    @Override
    public final ReturnItem validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 6, lineNum, filePath, errors)) return null;

        String returnId = fields[0].trim();
        String sku      = fields[1].trim();

        Integer quantity = ValidationUtils.parsePositiveInteger(fields[2].trim(), "qty", lineNum, filePath, errors);
        if (quantity == null) return null;

        String reason   = fields[3].trim();

        Instant timestamp = ValidationUtils.parseTimestamp(
                importer.normalizeDateTime(fields[4].trim()), "timestamp", lineNum, filePath, errors);
        if (timestamp == null) return null;

        // ✅ expiryDate is optional at parse time; only required if category == "groceries"
        String expiryRaw = importer.normalizeDateTime(fields[5].trim());
        LocalDate expiryDate = null;
        if (expiryRaw != null && !expiryRaw.isBlank()) {
            expiryDate = ValidationUtils.parseOptionalDate(expiryRaw, "expiryDate", lineNum, filePath, errors);
            if (expiryDate == null) return null; // invalid non-empty date
        }

        // Validate SKU so we can safely look up the item/category
        if (!ValidationUtils.validateSku(sku, "returnId " + returnId, lineNum, filePath, errors)) return null;

        //  if expiry is missing AND item category == "groceries", error & skip
        if (expiryDate == null) {
            Item item = WarehouseDataHolder.getInstance().getData().getItems().get(sku);
            String category = (item != null && item.getCategory() != null) ? item.getCategory().trim() : "";
            if ("Grocery".equalsIgnoreCase(category)) {
                errors.add(String.format(
                        "ERROR: File '%s', Line %d: Missing expiryDate for groceries SKU '%s' (returnId %s).",
                        filePath, lineNum, sku, returnId));
                return null;
            }
        }

        return new ReturnItem(returnId, sku, quantity, reason, timestamp, expiryDate);
    }
}
