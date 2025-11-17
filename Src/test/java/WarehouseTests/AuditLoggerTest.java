package WarehouseTests;

import org.junit.jupiter.api.Test;
import warehouse.planning.QuarantineQueue;
import warehouse.planning.RestockService;
import warehouse.planning.InspectionService;
import warehouse.Domain.ReturnItem;
import warehouse.util.AuditLogger;

import java.io.File;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class AuditLoggerTest {

    @Test
    public void testAuditLoggerCreatesFileAndLogsCorrectly() throws Exception {
        File logFile = new File("audit_log.txt");
        if (logFile.exists()) logFile.delete();

        AuditLogger auditLogger = new AuditLogger("audit_log.txt");
        QuarantineQueue queue = new QuarantineQueue();
        RestockService restockService = new RestockService(box -> {});
        InspectionService inspectionService = new InspectionService(queue, restockService, auditLogger);

        ReturnItem r1 = new ReturnItem("RET00001", "SKU0001", 10, "cycle", Instant.now(), LocalDate.now());
        queue.add(r1);

        inspectionService.processAll();

        assertTrue(logFile.exists(), "The audit_log.txt file should be created");
        assertTrue(logFile.length() > 0, "The audit_log.txt file should not be empty");
    }
}
