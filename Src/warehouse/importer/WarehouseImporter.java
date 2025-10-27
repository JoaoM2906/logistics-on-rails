package Src.warehouse.importer;

import Src.warehouse.util.WarehouseData;
import Src.warehouse.util.WarehouseDataHolder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates the import of all CSV files with dependency-aware sequencing.
 */
public class WarehouseImporter {
    private final List<AbstractCsvImporter<?>> importers = new ArrayList<>();

    public WarehouseImporter() {
        importers.add(new ItemImporter());
        importers.add(new BayImporter());
        importers.add(new OrderImporter());
        importers.add(new WagonImporter());
        importers.add(new OrderLineImporter());
        importers.add(new ReturnImporter());
    }

    public final List<String> importAll(String directoryPath) throws IOException {
        WarehouseData data = WarehouseDataHolder.getInstance().getData();
        data.clear();
        List<String> errors = new ArrayList<>();

        Path dir = Paths.get(directoryPath);


        if (!Files.isDirectory(dir)) {
            throw new IOException("Directory not found: " + directoryPath);
        }

        for (AbstractCsvImporter<?> importer : importers) {
            Path filePath = dir.resolve(importer.getFileName());
            if (!Files.exists(filePath)) {
                errors.add("ERROR: File not found: " + filePath);
                continue;
            }
            try {
                importer.importFile(filePath.toString(), data, errors);
            } catch (IOException e) {
                errors.add(String.format("ERROR: Failed to import %s: %s", importer.getFileName(), e.getMessage()));
            }
        }

        return errors;
    }

    public final WarehouseData getData() {
        return WarehouseDataHolder.getInstance().getData();
    }
}