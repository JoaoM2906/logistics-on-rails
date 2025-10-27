package Src.warehouse.importer;

import java.io.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Robust AuditLogger: writes timestamped lines and ensures the log file is kept
 * sorted from oldest -> newest by the timestamp at the start of each line.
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

    public void logRestocked(String returnId, String sku, int qty, Instant timestamp) throws IOException {
        String line = String.format("%s | returnId=%s | sku=%s | action=Restocked | qty=%d",
                FMT.format(timestamp), returnId, sku, qty);
        writeSorted(line);
    }

    public void logDiscarded(String returnId, String sku, Instant timestamp) throws IOException {
        String line = String.format("%s | returnId=%s | sku=%s | action=Discarded",
                FMT.format(timestamp), returnId, sku);
        writeSorted(line);
    }

    public void logPartial(String returnId, String sku, int qtyRestocked, int qtyDiscarded, Instant timestamp) throws IOException {
        String line = String.format("%s | returnId=%s | sku=%s | action=Partially Restocked | qtyRestocked=%d | qtyDiscarded=%d",
                FMT.format(timestamp), returnId, sku, qtyRestocked, qtyDiscarded);
        writeSorted(line);
    }

    /**
     * Read existing file lines, add the new line, sort by timestamp (oldest first),
     * and rewrite the file.
     */
    private synchronized void writeSorted(String newLine) throws IOException {
        File file = new File(logFile);
        List<String> lines = new ArrayList<>();

        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String l;
                while ((l = br.readLine()) != null) {
                    if (!l.trim().isEmpty()) lines.add(l);
                }
            }
        }

        lines.add(newLine);

        // Comparator: extract the timestamp substring before first " |", parse to LocalDateTime
        Comparator<String> cmp = (a, b) -> {
            LocalDateTime ta = extractTimestamp(a);
            LocalDateTime tb = extractTimestamp(b);
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1; // invalid timestamps go to the end
            if (tb == null) return -1;
            return ta.compareTo(tb); // oldest first
        };

        lines.sort(cmp);

        // Rewrite file (overwrite)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
        }

        // Also print newLine to console
        System.out.println(newLine);
    }

    /**
     * Extract timestamp at start of line up to the first " |" and parse it.
     * Returns null if can't parse.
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
