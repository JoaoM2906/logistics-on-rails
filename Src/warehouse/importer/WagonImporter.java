package Src.warehouse.importer;

import Src.warehouse.model.Wagon;
import Src.warehouse.model.Item;
import Src.warehouse.util.ValidationUtils;
import Src.warehouse.util.WarehouseData;
import Src.warehouse.util.WarehouseDataHolder; // 🔸 add this

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Imports wagons from wagons.csv.
 */
public class WagonImporter extends AbstractCsvImporter<Wagon> {
    public WagonImporter() {
        super("wagons.csv", new WagonValidator());
    }

    @Override
    protected final void addToData(Wagon wagon, WarehouseData data) {
        data.addWagon(wagon);
    }

    @Override
    protected final String normalizeDateTime(String dateTimeStr) {
        return dateTimeStr; // Pass through for Instant parsing
    }
}

class WagonValidator implements Validator<Wagon>, AbstractCsvImporterValidator<Wagon> {
    private AbstractCsvImporter<Wagon> importer;

    @Override
    public final void setImporter(AbstractCsvImporter<Wagon> importer) {
        this.importer = importer;
    }

    @Override
    public final Wagon validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 6, lineNum, filePath, errors)) return null;

        String wagonId = fields[0].trim();
        String boxId   = fields[1].trim();
        String sku     = fields[2].trim();

        Integer quantity = ValidationUtils.parsePositiveInteger(fields[3].trim(), "qty", lineNum, filePath, errors);
        if (quantity == null) return null;

        // ✅ expiryDate is OPTIONAL at parse time (we only error later if category == groceries)
        String expiryRaw = importer.normalizeDateTime(fields[4].trim());
        LocalDate expiryDate = null;
        if (expiryRaw != null && !expiryRaw.isBlank()) {
            expiryDate = ValidationUtils.parseOptionalDate(expiryRaw, "expiryDate", lineNum, filePath, errors);
            if (expiryDate == null) return null; // invalid non-empty date
        }

        Instant receivedAt = ValidationUtils.parseTimestamp(
                importer.normalizeDateTime(fields[5].trim()), "receivedAt", lineNum, filePath, errors);
        if (receivedAt == null) return null;

        // Validate SKU first so we can safely look up the item/category
        if (!ValidationUtils.validateSku(sku, "wagonId " + wagonId + " boxId " + boxId, lineNum, filePath, errors)) return null;

        if (expiryDate == null) {
            Item item = WarehouseDataHolder.getInstance().getData().getItems().get(sku);
            String category = (item != null && item.getCategory() != null) ? item.getCategory().trim() : "";
            if ("Grocery".equalsIgnoreCase(category)) {
                errors.add(String.format(
                        "ERROR: File '%s', Line %d: Missing expiryDate for groceries SKU '%s' (wagonId %s, boxId %s).",
                        filePath, lineNum, sku, wagonId, boxId));
                return null;
            }
        }

        return new Wagon(wagonId, boxId, sku, quantity, expiryDate, receivedAt);
    }
}
