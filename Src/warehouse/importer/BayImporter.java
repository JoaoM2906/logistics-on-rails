package Src.warehouse.importer;

import Src.warehouse.model.Bay;
import Src.warehouse.util.ValidationUtils;
import Src.warehouse.util.WarehouseData;

import java.util.List;

/**
 * Imports bays from bays.csv using semicolon
 */
public class BayImporter extends AbstractCsvImporter<Bay> {
    public BayImporter() {
        super("bays.csv", new BayValidator());
    }

    @Override
    protected final void addToData(Bay bay, WarehouseData data) {
        data.addBay(bay);
    }

    @Override
    protected final String[] splitLine(String line) {
        return line.split(";", -1); // Split on semicolon, preserve empty fields
    }
}

class BayValidator implements Validator<Bay> {
    @Override
    public final Bay validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 4, lineNum, filePath, errors)) return null;
        String warehouseId = fields[0].trim();
        String aisle = fields[1].trim();
        Integer bayNumber = ValidationUtils.parsePositiveInteger(fields[2].trim(), "bay", lineNum, filePath, errors);
        if (bayNumber == null) return null;
        Integer capacityBoxes = ValidationUtils.parsePositiveInteger(fields[3].trim(), "capacityBoxes", lineNum, filePath, errors);
        if (capacityBoxes == null) return null;
        return new Bay(warehouseId, Integer.parseInt(aisle), bayNumber, capacityBoxes);
    }
}