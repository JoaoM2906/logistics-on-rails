package warehouse.Infrastructure;

import java.util.List;

/**
 * Functional interface for mapping a CSV row to a domain object.
 *
 * @param <T> the type of the domain object
 */
@FunctionalInterface
public interface CsvMapper<T> {
  /**
   * Maps a CSV row to a domain object.
   *
   * @param columns    the array of column values from the CSV row
   * @param lineNumber the line number in the CSV file (1-based)
   * @param errors     the list to add validation errors to
   * @param fileName   the name of the CSV file
   * @return the mapped domain object, or null if validation fails
   */
  T map(String[] columns, int lineNumber, List<ValidationError> errors, String fileName);
}