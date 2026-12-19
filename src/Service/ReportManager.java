package Service;

import filehandling.FileManager;
import java.util.ArrayList;
import java.util.List;
import model.Report;

// ReportManager handles the rules for reports.
// The GUI calls this class, and this class calls FileManager to read/save data.
public class ReportManager {

    // Proposed values (team can change these)
    public static final String STATUS_PENDING_REVIEW = "PENDING_REVIEW";
    public static final String PRIORITY_NOT_SET = "NOT_SET";
    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";

    private FileManager fileManager = new FileManager();

    // ---------- CREATE ----------

    public Report createReport(String location, String area, String description, String reportedBy) {
        // Check every input first
        if (!isTextOk(location) || !isTextOk(area) || !isTextOk(description) || !isTextOk(reportedBy)) {
            throw new IllegalArgumentException("Fields cannot be empty or contain commas.");
        }

        String id = fileManager.generateReportID();
        Report report = new Report(id, location.trim(), area.trim(), description.trim(),
                PRIORITY_NOT_SET, STATUS_PENDING_REVIEW, reportedBy.trim());

        fileManager.saveReport(report);
        return report;
    }

    // ---------- READ ----------

    public List<Report> getAllReports() {
        return fileManager.readReports();
    }

    // Returns the report with this ID, or null if not found
    public Report getReportById(String reportID) {
        List<Report> reports = getAllReports();
        for (Report r : reports) {
            if (r.getReportID().equals(reportID)) {
                return r;
            }
        }
        return null;
    }

    // ---------- SEARCH ----------

    // Finds reports whose area contains the given text (ignores capital/small letters)
    public List<Report> searchReportsByArea(String area) {
        List<Report> result = new ArrayList<>();
        if (area == null) {
            return result;
        }

        List<Report> reports = getAllReports();
        for (Report r : reports) {
            if (r.getArea().toLowerCase().contains(area.trim().toLowerCase())) {
                result.add(r);
            }
        }
        return result;
    }

    // ---------- FILTER ----------

    // Give "" (empty) for status or priority if you do not want to filter by it
    public List<Report> filterReports(String status, String priority) {
        List<Report> result = new ArrayList<>();

        List<Report> reports = getAllReports();
        for (Report r : reports) {
            boolean statusMatches = status.isEmpty() || r.getStatus().equals(status);
            boolean priorityMatches = priority.isEmpty() || r.getPriority().equals(priority);

            if (statusMatches && priorityMatches) {
                result.add(r);
            }
        }
        return result;
    }

    // ---------- UPDATE ----------

    public boolean updateReport(String reportID, String location, String area, String description) {
        if (!isTextOk(location) || !isTextOk(area) || !isTextOk(description)) {
            throw new IllegalArgumentException("Fields cannot be empty or contain commas.");
        }

        List<Report> reports = getAllReports();
        for (Report r : reports) {
            if (r.getReportID().equals(reportID)) {
                r.updateReport(location.trim(), area.trim(), description.trim());
                return fileManager.updateReports(reports);
            }
        }
        return false; // report not found
    }

    public boolean updatePriority(String reportID, String priority) {
        if (!priority.equals(PRIORITY_LOW) && !priority.equals(PRIORITY_MEDIUM) && !priority.equals(PRIORITY_HIGH)) {
            throw new IllegalArgumentException("Priority must be LOW, MEDIUM or HIGH.");
        }

        List<Report> reports = getAllReports();
        for (Report r : reports) {
            if (r.getReportID().equals(reportID)) {
                r.setPriority(priority);
                return fileManager.updateReports(reports);
            }
        }
        return false;
    }

    // TaskManager will use this later to keep report status updated
    public boolean updateStatus(String reportID, String newStatus) {
        if (!isTextOk(newStatus)) {
            throw new IllegalArgumentException("Status cannot be empty or contain commas.");
        }

        List<Report> reports = getAllReports();
        for (Report r : reports) {
            if (r.getReportID().equals(reportID)) {
                r.setStatus(newStatus.trim());
                return fileManager.updateReports(reports);
            }
        }
        return false;
    }

    // ---------- DELETE ----------

    public boolean deleteReport(String reportID) {
        List<Report> reports = getAllReports();
        for (Report r : reports) {
            if (r.getReportID().equals(reportID)) {
                reports.remove(r);
                return fileManager.updateReports(reports);
            }
        }
        return false;
    }

    // ---------- HELPER ----------

    // Text is OK if it is not empty and has no comma (because reports.txt uses commas)
    private boolean isTextOk(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        if (text.contains(",")) {
            return false;
        }
        return true;
    }
}
