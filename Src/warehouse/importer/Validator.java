package Src.warehouse.importer;

import java.util.List;

/**
 * Interface for validating and creating objects from CSV fields.
 *
 * @param <T> The type of object to create.
 */
public interface Validator<T> {
    T validateAndCreate(String[] fields, int lineNum, String filePath, List<String> errors);
}