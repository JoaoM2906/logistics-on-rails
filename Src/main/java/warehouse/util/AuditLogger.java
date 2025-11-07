package warehouse.util;

import java.io.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Handles audit logging for inspected returns (US05).
 * Each entry is timestamped with the current date/time when the log is written, and stored in chronological order (oldest → newest).
 */
public class AuditLogger {
    private final String logFile;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
    private static final DateTimeFormatter PARSE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public AuditLogger() {
        this("audit_log.txt");
    }

    public AuditLogger(String logFile) {
        this.logFile = logFile;
    }

    public final void logRestocked(String returnId, String sku, int qty) throws IOException {
        Instant timestamp = Instant.now();
        String line = String.format(
                "%s | returnId=%s | sku=%s | action=Restocked | qty=%d",
                FMT.format(timestamp), returnId, sku, qty
        );
        writeSorted(line);
    }

    public final void logDiscarded(String returnId, String sku) throws IOException {
        Instant timestamp = Instant.now();
        String line = String.format(
                "%s | returnId=%s | sku=%s | action=Discarded",
                FMT.format(timestamp), returnId, sku
        );
        writeSorted(line);
    }

    public final void logPartial(String returnId, String sku, int qtyRestocked, int qtyDiscarded) throws IOException {
        Instant timestamp = Instant.now();
        String line = String.format(
                "%s | returnId=%s | sku=%s | action=Partially Restocked | qtyRestocked=%d | qtyDiscarded=%d",
                FMT.format(timestamp), returnId, sku, qtyRestocked, qtyDiscarded
        );
        writeSorted(line);
    }

    //    /**
//     * Reads the existing audit log, adds the new line, sorts it by timestamp (oldest → newest),
//     * and overwrites the log file.
//     */
    private synchronized void writeSorted(String newLine) throws IOException {
        File file = new File(logFile);
        List<String> lines = new ArrayList<>();

        // Read existing entries (if file exists)
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String l;
                while ((l = br.readLine()) != null) {
                    if (!l.trim().isEmpty()) lines.add(l);
                }
            }
        }

        lines.add(newLine);


        lines.sort((a, b) -> {
            LocalDateTime ta = extractTimestamp(a);
            LocalDateTime tb = extractTimestamp(b);
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return ta.compareTo(tb);
        });

        // Rewrite file
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        }

        // Removed: Show the newest entry in console
        // System.out.println(newLine);
    }

    /**
     * Extracts and parses the timestamp at the beginning of a log line.
     */
    private LocalDateTime extractTimestamp(String line) {
        if (line == null) return null;
        int idx = line.indexOf(" |");
        if (idx <= 0) return null;
        String ts = line.substring(0, idx).trim();
        try {
            return LocalDateTime.parse(ts, PARSE_FMT);
        } catch (Exception e) {
            return null;
        }
    }
}