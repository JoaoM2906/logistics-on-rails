package Src.warehouse.importer;

import Src.warehouse.model.Item;
import Src.warehouse.util.ValidationUtils;
import Src.warehouse.util.WarehouseData;

import java.util.List;

/**
 * Imports items from items.csv.
 */
public class ItemImporter extends AbstractCsvImporter<Item> {
    public ItemImporter() {
        super("items.csv", new ItemValidator());
    }

    @Override
    protected final void addToData(Item item, WarehouseData data) {
        data.addItem(item);
    }
}

class ItemValidator implements Validator<Item> {
    @Override
    public final Item validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors) {
        if (!ValidationUtils.validateFieldCount(fields, 6, lineNum, filePath, errors)) return null;
        String sku = fields[0].trim();
        String name = fields[1].trim();
        String category = fields[2].trim();
        String unit = fields[3].trim();
        Double volume = ValidationUtils.parsePositiveDouble(fields[4].trim(), "volume", lineNum, filePath, errors);
        if (volume == null) return null;
        Double unitWeight = ValidationUtils.parsePositiveDouble(fields[5].trim(), "unitWeight", lineNum, filePath, errors);
        if (unitWeight == null) return null;
        return new Item(sku, name, category, unit, volume, unitWeight);
    }
}