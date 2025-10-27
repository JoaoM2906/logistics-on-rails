package Src.warehouse.planning;

import Src.warehouse.model.ReturnItem;
import Src.warehouse.importer.AuditLogger;
import java.time.Instant;
import java.time.LocalDate;
import java.io.IOException;

/**
 * Processes quarantined returns: discards or restocks based on reason and expiry.
 * (Implements USEI05)
 */
public class InspectionService {
    private final QuarantineQueue queue;
    private final RestockService restockService;
    private final AuditLogger auditLogger;

    public InspectionService(QuarantineQueue queue, RestockService restockService, AuditLogger auditLogger) {
        this.queue = queue;
        this.restockService = restockService;
        this.auditLogger = auditLogger;
    }

    /**
     * Processes all items in quarantine (latest first), ensuring that
     * each inspection is logged with the timestamp from returns.csv.
     */
    public void processAll() {
        while (!queue.isEmpty()) {
            ReturnItem r = queue.poll();
            try {
                processSingle(r);
            } catch (Exception e) {
                System.err.println("[USEI05] Failed processing returnId=" + r.getReturnId() + ": " + e.getMessage());
            }
        }
    }

    private void processSingle(ReturnItem r) {
        int qty = r.getQuantity();
        String sku = r.getSku();
        String returnId = r.getReturnId();
        LocalDate expiry = r.getExpiryDate();
        Instant now = Instant.now();
        String reason = r.getReason() == null ? "" : r.getReason().toLowerCase();

        try {
            // Expired or damaged → discard
            if (reason.contains("expired") ||
                    (expiry != null && expiry.isBefore(now.atZone(java.time.ZoneId.systemDefault()).toLocalDate()))) {
                auditLogger.logDiscarded(returnId, sku, r.getTimestamp());
                return;
            }

            if (reason.contains("damaged")) {
                auditLogger.logDiscarded(returnId, sku, r.getTimestamp());
                return;
            }

            // Cycle count → partial restock
            if (reason.contains("cycle")) {
                int restockQty = Math.max(0, qty - 1);
                int discardQty = qty - restockQty;
                if (restockQty > 0) {
                    restockService.restock(r, restockQty);
                }
                auditLogger.logPartial(returnId, sku, restockQty, discardQty, r.getTimestamp());
            }
            // Customer remorse or other → full restock
            else {
                restockService.restock(r, qty);
                auditLogger.logRestocked(returnId, sku, qty, r.getTimestamp());
            }
        } catch (IOException io) {
            System.err.println("[USEI05] I/O error while logging for returnId=" + returnId + ": " + io.getMessage());
        } catch (Exception ex) {
            System.err.println("[USEI05] Error processing returnId=" + returnId + ": " + ex.getMessage());
        }
    }
}
