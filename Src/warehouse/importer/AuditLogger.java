package Src.warehouse.importer;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Handles audit logging for return inspections.
 */
public class AuditLogger {
    private final String logFile;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public AuditLogger() {
        this("audit_log.txt");
    }

    public AuditLogger(String logFile) {
        this.logFile = logFile;
    }

    public void logRestocked(String returnId, String sku, int qty) throws IOException {
        log(String.format("returnId=%s | sku=%s | action=Restocked | qty=%d", returnId, sku, qty));
    }

    public void logDiscarded(String returnId, String sku) throws IOException {
        log(String.format("returnId=%s | sku=%s | action=Discarded", returnId, sku));
    }

    public void logPartial(String returnId, String sku, int qtyRestocked, int qtyDiscarded) throws IOException {
        log(String.format(
                "returnId=%s | sku=%s | action=Partially Restocked | qtyRestocked=%d | qtyDiscarded=%d",
                returnId, sku, qtyRestocked, qtyDiscarded));
    }

    private void log(String details) throws IOException {
        String timestamp = LocalDateTime.now().format(FMT);
        String line = String.format("%s | %s%n", timestamp, details);
        try (FileWriter fw = new FileWriter(logFile, true)) {
            fw.write(line);
        }
        System.out.print(line); // opcional — mostra também na consola
    }
}
