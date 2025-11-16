package warehouse.Infrastructure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores imported data and validation errors using generics for flexibility.
 */
public class DataHolder {
  private final Map<String, List<?>> data = new HashMap<>();
  private final List<ValidationError> errors = new ArrayList<>();

  /**
   * Adds a list of objects for the specified data type.
   *
   * @param dataType the type of data (e.g., "items")
   * @param items    the list of objects
   * @param <T>      the type of objects
   */
  public <T> void addData(String dataType, List<T> items) {
    data.put(dataType, items);
  }

  /**
   * Retrieves the list of objects for the specified data type.
   *
   * @param dataType the type of data (e.g., "items")
   * @param <T>      the type of objects
   * @return the list of objects, or empty list if not found
   */
  @SuppressWarnings("unchecked")
  public <T> List<T> getData(String dataType) {
    return (List<T>) data.getOrDefault(dataType, new ArrayList<>());
  }

  /**
   * Adds validation errors to the error list.
   *
   * @param newErrors the errors to add
   */
  public void addErrors(List<ValidationError> newErrors) {
    errors.addAll(newErrors);
  }

  /**
   * Retrieves all validation errors.
   *
   * @return the list of errors
   */
  public List<ValidationError> getErrors() {
    return new ArrayList<>(errors);
  }

  /**
   * Clears all data and errors.
   */
  public void clear() {
    data.clear();
    errors.clear();
  }
}