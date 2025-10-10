package warehouse.importer;

import warehouse.model.Wagon;
import warehouse.util.ValidationUtils;
import warehouse.util.WarehouseData;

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
    protected void addToData(Wagon wagon, WarehouseData data) {
        data.addWagon(wagon);
    }
}

class WagonValidator implements Validator<Wagon> {
    @Override
    public Wagon validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 6, lineNum, filePath, errors)) return null;
        String wagonId = fields[0].trim();
        String boxId = fields[1].trim();
        String sku = fields[2].trim();
        Integer quantity = ValidationUtils.parsePositiveInteger(fields[3].trim(), "qty", lineNum, filePath, errors);
        if (quantity == null) return null;
        LocalDate expiryDate = ValidationUtils.parseOptionalDate(fields[4].trim(), "expiryDate", lineNum, filePath, errors);
        Instant receivedAt = ValidationUtils.parseTimestamp(fields[5].trim(), "receivedAt", lineNum, filePath, errors);
        if (receivedAt == null) return null;
        if (!ValidationUtils.validateSku(sku, "wagonId " + wagonId + " boxId " + boxId, lineNum, filePath, errors)) return null;
        return new Wagon(wagonId, boxId, sku, quantity, expiryDate, receivedAt);
    }
}