package warehouse.Infrastructure;

import java.util.Objects;

/**
 * Represents a validation error encountered during CSV import.
 * Stores the file name, line number, and error message.
 */
public class ValidationError {
  private final String fileName;
  private final int lineNumber;
  private final String message;

  /**
   * Constructs a new ValidationError.
   *
   * @param fileName   the name of the CSV file where the error occurred
   * @param lineNumber the line number in the CSV file (1-based, -1 if unknown)
   * @param message    the error message describing the issue
   */
  public ValidationError(String fileName, int lineNumber, String message) {
    this.fileName = fileName;
    this.lineNumber = lineNumber;
    this.message = message;
  }

  public String getFileName() {
    return fileName;
  }

  public int getLineNumber() {
    return lineNumber;
  }

  public String getMessage() {
    return message;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ValidationError that = (ValidationError) o;
    return lineNumber == that.lineNumber &&
        Objects.equals(fileName, that.fileName) &&
        Objects.equals(message, that.message);
  }

  @Override
  public int hashCode() {
    return Objects.hash(fileName, lineNumber, message);
  }

  @Override
  public String toString() {
    return String.format("ValidationError{fileName='%s', lineNumber=%d, message='%s'}",
        fileName, lineNumber, message);
  }
}