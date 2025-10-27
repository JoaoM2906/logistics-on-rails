package Src.warehouse.importer;

import Src.warehouse.util.WarehouseData;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

/**
 * Abstract base class for CSV importers with generic type support.
 *
 * @param <T> The type of object being imported.
 */
public abstract class AbstractCsvImporter<T> {
    private final String fileName;
    private final Validator<T> validator;

    protected AbstractCsvImporter(String fileName, Validator<T> validator) {
        this.fileName = fileName;
        this.validator = validator;
        if (validator instanceof AbstractCsvImporterValidator) {
            ((AbstractCsvImporterValidator<T>) validator).setImporter(this);
        }
    }

    public final String getFileName() {
        return fileName;
    }

    public final void importFile(String filePath, WarehouseData data, List<String> errors) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            reader.readLine(); // Skip header
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                String[] fields = splitLine(line);
                T validatedObject = validator.validateAndCreate(fields, lineNum, filePath, errors);
                if (validatedObject != null) {
                    addToData(validatedObject, data);
                }
            }
        }
    }

    protected abstract void addToData(T validatedObject, WarehouseData data);
    protected String[] splitLine(String line) {
        String clean = (line == null) ? "" : line.replace("\uFEFF", "");
        // IMPORTANT: keep trailing empty columns
        return clean.split(",", -1);
    }

    protected String normalizeDateTime(String dateTimeStr) {
        return dateTimeStr; // Default: return unchanged
    }
}

interface AbstractCsvImporterValidator<T> {
    void setImporter(AbstractCsvImporter<T> importer);
}