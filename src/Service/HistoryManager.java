
package Service;


import filehandling.FileManager;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import java.util.List;

// HistoryManager keeps a record of everything that happens in the system.
// Other managers call logActivity(...) after an important action.
// Each history line looks like:
// 2026-12-18 14:30 | REPORT_CREATED | R001 | Report created by Rahim
public class HistoryManager {

    // Action names (use these so everyone writes the same words)
    public static final String CLEANUP_SUBMITTED = "CLEANUP_SUBMITTED";
    public static final String REPORT_CREATED = "REPORT_CREATED";
    public static final String REPORT_UPDATED = "REPORT_UPDATED";
    public static final String PRIORITY_SET = "PRIORITY_SET";
    public static final String INSPECTOR_ASSIGNED = "INSPECTOR_ASSIGNED";
    public static final String INSPECTION_SUBMITTED = "INSPECTION_SUBMITTED";
    public static final String CLEANUP_ASSIGNED = "CLEANUP_ASSIGNED";
    public static final String CLEANUP_STARTED = "CLEANUP_STARTED";
    public static final String CLEANUP_COMPLETED = "CLEANUP_COMPLETED";
    public static final String CLEANUP_VERIFIED = "CLEANUP_VERIFIED";
    public static final String VERIFICATION_FAILED = "VERIFICATION_FAILED";

    private FileManager fileManager = new FileManager();

    // ---------- WRITE ----------

    // Adds one new line to the history
    public void logActivity(String action, String reportID, String details) {

    // Validate action
    if (action == null || action.trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Action cannot be empty.");
    }

    // Get current date and time
    LocalDateTime now = LocalDateTime.now();

    DateTimeFormatter format =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    String time = now.format(format);

    // Create history record
    String line = time + " | "
            + cleanText(action) + " | "
            + cleanText(reportID) + " | "
            + cleanText(details);

    // Save history record
    fileManager.saveHistory(line);
}

    // ---------- READ ----------

    // Returns all history lines, NEWEST FIRST
    public List getAllHistory() {
        // The file has the oldest line first
        List oldestFirst = fileManager.readHistory();

        // New list: we fill it from the last line to the first line
        List newestFirst = new ArrayList();
        for (int i = oldestFirst.size() - 1; i >= 0; i--) {
            String line = (String) oldestFirst.get(i);
            newestFirst.add(line);
        }
        return newestFirst;
    }

    // ---------- HELPER ----------

    // "|" is our separator and a new line would break the file, so we remove them
    private String cleanText(String text) {
        if (text == null) {
            return "";
        }
        text = text.replace("|", "/");
        text = text.replace("\n", " ");
        text = text.replace("\r", " ");
        return text.trim();
    }
}
