package warehouse.importer;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes inspection results to an external audit log file.
 */
public class AuditLogger {
    private final String filePath;

    public AuditLogger(String filePath) {
        this.filePath = filePath;
    }

    private void log(String message) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + " | " + message);
            writer.newLine();
        }
    }

    public void logRestocked(String returnId, String sku, int qty) throws IOException {
        log(String.format("returnId=%s | sku=%s | action=Restocked | qty=%d", returnId, sku, qty));
    }

    public void logDiscarded(String returnId, String sku) throws IOException {
        log(String.format("returnId=%s | sku=%s | action=Discarded", returnId, sku));
    }

    public void logPartial(String returnId, String sku, int qtyRestocked, int qtyDiscarded) throws IOException {
        log(String.format(
                "returnId=%s | sku=%s | action=Partial | qtyRestocked=%d | qtyDiscarded=%d",
                returnId, sku, qtyRestocked, qtyDiscarded
        ));
    }
}
