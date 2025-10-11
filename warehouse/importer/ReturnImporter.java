package warehouse.importer;

import warehouse.model.ReturnItem;
import warehouse.util.ValidationUtils;
import warehouse.util.WarehouseData;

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
    protected void addToData(ReturnItem returnItem, WarehouseData data) {
        data.addReturn(returnItem);
    }

    @Override
    protected String normalizeDateTime(String dateTimeStr) {
        return dateTimeStr; // Pass through for Instant parsing
    }
}

class ReturnValidator implements Validator<ReturnItem>, AbstractCsvImporterValidator<ReturnItem> {
    private AbstractCsvImporter<ReturnItem> importer;

    @Override
    public void setImporter(AbstractCsvImporter<ReturnItem> importer) {
        this.importer = importer;
    }

    @Override
    public ReturnItem validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 6, lineNum, filePath, errors)) return null;
        String returnId = fields[0].trim();
        String sku = fields[1].trim();
        Integer quantity = ValidationUtils.parsePositiveInteger(fields[2].trim(), "qty", lineNum, filePath, errors);
        if (quantity == null) return null;
        String reason = fields[3].trim();
        Instant timestamp = ValidationUtils.parseTimestamp(importer.normalizeDateTime(fields[4].trim()), "timestamp", lineNum, filePath, errors);
        if (timestamp == null) return null;
        LocalDate expiryDate = ValidationUtils.parseOptionalDate(importer.normalizeDateTime(fields[5].trim()), "expiryDate", lineNum, filePath, errors);
        if (!ValidationUtils.validateSku(sku, "returnId " + returnId, lineNum, filePath, errors)) return null;
        return new ReturnItem(returnId, sku, quantity, reason, timestamp, expiryDate);
    }
}