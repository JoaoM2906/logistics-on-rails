package warehouse.importer;

import warehouse.model.Bay;
import warehouse.util.ValidationUtils;
import warehouse.util.WarehouseData;

import java.util.List;

/**
 * Imports bays from bays.csv.
 */
public class BayImporter extends AbstractCsvImporter<Bay> {
    public BayImporter() {
        super("bays.csv", new BayValidator());
    }

    @Override
    protected void addToData(Bay bay, WarehouseData data) {
        data.addBay(bay);
    }
}

class BayValidator implements Validator<Bay> {
    @Override
    public Bay validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 4, lineNum, filePath, errors)) return null;
        String warehouseId = fields[0].trim();
        String aisle = fields[1].trim();
        Integer bayNumber = ValidationUtils.parsePositiveInteger(fields[2].trim(), "bay", lineNum, filePath, errors);
        if (bayNumber == null) return null;
        Integer capacityBoxes = ValidationUtils.parsePositiveInteger(fields[3].trim(), "capacityBoxes", lineNum, filePath, errors);
        if (capacityBoxes == null) return null;
        return new Bay(warehouseId, aisle, bayNumber, capacityBoxes);
    }
}