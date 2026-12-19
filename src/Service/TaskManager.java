package Service;

import exception.TaskException;
import filehandling.FileManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.CleaningTeam;
import model.CleanupTask;
import model.InspectionTask;
import model.Inspector;
import model.Report;
import model.Task;

public class TaskManager {

    private final FileManager fileManager;
    private final ReportManager reportManager;
    private final InspectorManager inspectorManager;
    private final TeamManager teamManager;
    private final HistoryManager historyManager;
    private List<Task> tasks;

    public TaskManager() {
        this.fileManager = new FileManager();
        this.reportManager = new ReportManager();
        this.inspectorManager = new InspectorManager();
        this.teamManager = new TeamManager();
        this.historyManager = new HistoryManager();
        this.tasks = new ArrayList<>();
        loadAllTasks();
    }

    public TaskManager(ReportManager reportManager, InspectorManager inspectorManager, TeamManager teamManager) {
        this.fileManager = new FileManager();
        this.reportManager = reportManager != null ? reportManager : new ReportManager();
        this.inspectorManager = inspectorManager != null ? inspectorManager : new InspectorManager();
        this.teamManager = teamManager != null ? teamManager : new TeamManager();
        this.historyManager = new HistoryManager();
        this.tasks = new ArrayList<>();
        loadAllTasks();
    }

    public void addInspectionTask(String reportID, String assignedTo, String status, LocalDate deadline,String siteCondition, String larvaeFound, String requiredAction, String remarks)
            throws TaskException {
        String cleanReportId = reportID != null ? reportID.trim() : "";
        String cleanAssignee = assignedTo != null ? assignedTo.trim() : "";

        if (cleanReportId.isEmpty()) {
            throw new IllegalArgumentException("Report ID cannot be empty.");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("Deadline cannot be empty.");
        }

        Report report = reportManager.getReportById(cleanReportId);
        if (report == null) {
            throw new TaskException("Report ID not found: " + cleanReportId);
        }
        if ("COMPLETED".equalsIgnoreCase(report.getStatus())) {
            throw new TaskException("Cannot assign inspection to a completed report.");
        }

        String taskID = fileManager.generateTaskID();
        InspectionTask task = new InspectionTask(taskID, cleanReportId, cleanAssignee, status, deadline,
                siteCondition, larvaeFound, requiredAction, remarks);
        tasks.add(task);
        saveAllTasks();

        if (!cleanAssignee.isEmpty()) {
            setInspectorAvailability(cleanAssignee, false);
            reportManager.updateStatus(cleanReportId, "INSPECTION_ASSIGNED");
            historyManager.logActivity(
                    HistoryManager.INSPECTOR_ASSIGNED,
                    cleanReportId,
                    "Inspection " + taskID + " assigned to " + cleanAssignee
            );
        }
    }

    public void addCleanupTask(String reportID, String assignedTo, String status, LocalDate deadline,
                               String actionTaken, String remarks, boolean verified) {
        String cleanReportId = reportID != null ? reportID.trim() : "";
        String cleanAssignee = assignedTo != null ? assignedTo.trim() : "";

        if (cleanReportId.isEmpty()) {
            throw new IllegalArgumentException("Report ID cannot be empty.");
        }
        if (deadline == null) {
            throw new IllegalArgumentException("Deadline cannot be empty.");
        }

        String taskID = fileManager.generateTaskID();
        CleanupTask task = new CleanupTask(taskID, cleanReportId, cleanAssignee, status, deadline,
                actionTaken, remarks, verified);
        tasks.add(task);
        saveAllTasks();

        if (!cleanAssignee.isEmpty()) {
            setTeamAvailability(cleanAssignee, false);
            reportManager.updateStatus(cleanReportId, "CLEANUP_ASSIGNED");
            historyManager.logActivity(
                    HistoryManager.CLEANUP_ASSIGNED,
                    cleanReportId,
                    "Cleanup " + taskID + " assigned to " + cleanAssignee
            );
        }
    }

    public Task getTaskByID(String taskID) {
        if (taskID == null) {
            return null;
        }
        for (Task task : tasks) {
            if (taskID.trim().equalsIgnoreCase(task.getTaskID())) {
                return task;
            }
        }
        return null;
    }

    public List<Task> getTasksByReportID(String reportID) {
        List<Task> result = new ArrayList<>();
        if (reportID == null) {
            return result;
        }
        for (Task task : tasks) {
            if (reportID.trim().equalsIgnoreCase(task.getReportID())) {
                result.add(task);
            }
        }
        return result;
    }

    public List<Task> getTasksByStatus(String status) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (status != null && status.equalsIgnoreCase(task.getStatus())) {
                result.add(task);
            }
        }
        return result;
    }

    public List<Task> getTasksByAssignedTo(String assignedTo) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (assignedTo != null && assignedTo.trim().equalsIgnoreCase(task.getAssignedTo())) {
                result.add(task);
            }
        }
        return result;
    }

    public List<Task> getPendingTasks() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if ("PENDING".equalsIgnoreCase(task.getStatus())) {
                result.add(task);
            }
        }
        return result;
    }

    public List<Task> getOverdueTasks() {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task.isOverdue()) {
                result.add(task);
            }
        }
        return result;
    }

    public List<InspectionTask> getInspectionTasks() {
        List<InspectionTask> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task instanceof InspectionTask inspectionTask) {
                result.add(inspectionTask);
            }
        }
        return result;
    }

    public List<CleanupTask> getCleanupTasks() {
        List<CleanupTask> result = new ArrayList<>();
        for (Task task : tasks) {
            if (task instanceof CleanupTask cleanupTask) {
                result.add(cleanupTask);
            }
        }
        return result;
    }

    public void startTask(String taskID) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (!"PENDING".equalsIgnoreCase(task.getStatus())) {
            throw new TaskException("Task cannot be started!");
        }

        task.startTask();
        saveAllTasks();

        if (task instanceof InspectionTask) {
            reportManager.updateStatus(task.getReportID(), "INSPECTION_IN_PROGRESS");
        } else if (task instanceof CleanupTask) {
            reportManager.updateStatus(task.getReportID(), "CLEANUP_IN_PROGRESS");
            historyManager.logActivity(
                    HistoryManager.CLEANUP_STARTED,
                    task.getReportID(),
                    "Cleanup task " + taskID + " started"
            );
        }
    }

    public void completeTask(String taskID) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (!"IN_PROGRESS".equalsIgnoreCase(task.getStatus())) {
            throw new TaskException("Task cannot be completed!");
        }

        task.completeTask();
        saveAllTasks();

        if (task instanceof InspectionTask) {
            setInspectorAvailability(task.getAssignedTo(), true);
            reportManager.updateStatus(task.getReportID(), "INSPECTION_COMPLETED");
        } else if (task instanceof CleanupTask) {
            setTeamAvailability(task.getAssignedTo(), true);
            reportManager.updateStatus(task.getReportID(), "PENDING_VERIFICATION");
            historyManager.logActivity(
                    HistoryManager.CLEANUP_COMPLETED,
                    task.getReportID(),
                    "Cleanup task " + taskID + " completed"
            );
        }
    }

    public void submitInspectionResult(String taskID, String siteCondition, String larvaeFound,
                                       String requiredAction, String remarks) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (task instanceof InspectionTask inspectionTask) {
            if (!"IN_PROGRESS".equalsIgnoreCase(task.getStatus())) {
                throw new TaskException("Inspection task must be in progress!");
            }
            inspectionTask.submitInspectionResult(siteCondition, larvaeFound, requiredAction, remarks);
            saveAllTasks();
            historyManager.logActivity(
                    HistoryManager.INSPECTION_SUBMITTED,
                    inspectionTask.getReportID(),
                    "Inspection " + taskID + " submitted (Larvae: " + larvaeFound + ")"
            );
        } else {
            throw new TaskException("This is not an Inspection Task!");
        }
    }

    public void submitCleanupResult(String taskID, String actionTaken, String remarks) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (task instanceof CleanupTask cleanupTask) {
            if (!"IN_PROGRESS".equalsIgnoreCase(cleanupTask.getStatus())) {
                throw new TaskException("Cleanup task must be in progress!");
            }
            cleanupTask.submitCleanupResult(actionTaken, remarks);
            saveAllTasks();
            historyManager.logActivity(
                    HistoryManager.CLEANUP_SUBMITTED,
                    cleanupTask.getReportID(),
                    "Cleanup result submitted for " + taskID
            );
        } else {
            throw new TaskException("This is not a Cleanup Task!");
        }
    }

    public void verifyCleanup(String taskID, boolean verified) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (task instanceof CleanupTask cleanupTask) {
            if (!"COMPLETED".equalsIgnoreCase(cleanupTask.getStatus())
                    && !"VERIFICATION_FAILED".equalsIgnoreCase(cleanupTask.getStatus())) {
                throw new TaskException("Cleanup must be completed before verification!");
            }
            cleanupTask.verifyCleanup(verified);
            if (verified) {
                cleanupTask.setStatus("COMPLETED");
                saveAllTasks();
                reportManager.updateStatus(cleanupTask.getReportID(), "COMPLETED");
                historyManager.logActivity(
                        HistoryManager.CLEANUP_VERIFIED,
                        cleanupTask.getReportID(),
                        "Cleanup " + taskID + " verified as PASS"
                );
            } else {
                cleanupTask.setStatus("VERIFICATION_FAILED");
                saveAllTasks();
                reportManager.updateStatus(cleanupTask.getReportID(), ReportManager.STATUS_PENDING_REVIEW);
                historyManager.logActivity(
                        HistoryManager.VERIFICATION_FAILED,
                        cleanupTask.getReportID(),
                        "Cleanup " + taskID + " verification FAILED"
                );
            }
        } else {
            throw new TaskException("This is not a Cleanup Task!");
        }
    }

    public void assignTask(String taskID, String assignedTo) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (assignedTo == null || assignedTo.trim().isEmpty()) {
            throw new TaskException("Assignee name cannot be empty!");
        }

        String previousAssignee = task.getAssignedTo();
        String newAssignee = assignedTo.trim();

        task.setAssignedTo(newAssignee);
        saveAllTasks();

        if (task instanceof InspectionTask) {
            if (previousAssignee != null && !previousAssignee.isEmpty() && !previousAssignee.equalsIgnoreCase(newAssignee)) {
                setInspectorAvailability(previousAssignee, true);
            }
            setInspectorAvailability(newAssignee, false);
            reportManager.updateStatus(task.getReportID(), "INSPECTION_ASSIGNED");
            historyManager.logActivity(
                    HistoryManager.INSPECTOR_ASSIGNED,
                    task.getReportID(),
                    "Inspection " + taskID + " reassigned to " + newAssignee
            );
        } else if (task instanceof CleanupTask) {
            if (previousAssignee != null && !previousAssignee.isEmpty() && !previousAssignee.equalsIgnoreCase(newAssignee)) {
                setTeamAvailability(previousAssignee, true);
            }
            setTeamAvailability(newAssignee, false);
            reportManager.updateStatus(task.getReportID(), "CLEANUP_ASSIGNED");
            historyManager.logActivity(
                    HistoryManager.CLEANUP_ASSIGNED,
                    task.getReportID(),
                    "Cleanup " + taskID + " reassigned to " + newAssignee
            );
        }
    }

    public void updateTaskDeadline(String taskID, LocalDate newDeadline) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (newDeadline == null) {
            throw new TaskException("Deadline cannot be empty!");
        }
        task.setDeadline(newDeadline);
        saveAllTasks();
    }

    public List<Task> getTasksByDeadline(LocalDate deadline) {
        List<Task> result = new ArrayList<>();
        if (deadline == null) {
            return result;
        }
        for (Task task : tasks) {
            if (deadline.equals(task.getDeadline())) {
                result.add(task);
            }
        }
        return result;
    }

    public void createReinspectionTask(String taskID, LocalDate deadline) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }
        if (task instanceof CleanupTask cleanupTask) {
            if ((!"COMPLETED".equalsIgnoreCase(cleanupTask.getStatus())
                    && !"VERIFICATION_FAILED".equalsIgnoreCase(cleanupTask.getStatus()))
                    || cleanupTask.isVerified()) {
                throw new TaskException("Reinspection cannot be created!");
            }
            if (deadline == null) {
                throw new TaskException("Deadline cannot be empty!");
            }

            String taskId = fileManager.generateTaskID();
            InspectionTask reinspection = new InspectionTask(
                    taskId,
                    cleanupTask.getReportID(),
                    "",
                    "PENDING",
                    deadline,
                    "",
                    "NOT_CONFIRMED",
                    "",
                    "Reinspection required due to failed cleanup verification."
            );
            tasks.add(reinspection);
            saveAllTasks();
            reportManager.updateStatus(cleanupTask.getReportID(), ReportManager.STATUS_PENDING_REVIEW);
        } else {
            throw new TaskException("This is not a Cleanup Task!");
        }
    }

    public void saveAllTasks() {
        fileManager.saveTasks(tasks);
    }

    public void loadAllTasks() {
        List<Task> loaded = fileManager.readTasks();
        this.tasks = loaded != null ? loaded : new ArrayList<>();
    }

    public void deleteTask(String taskID) throws TaskException {
        Task task = getTaskByID(taskID);
        if (task == null) {
            throw new TaskException("Task not found!");
        }

        if (task instanceof InspectionTask) {
            setInspectorAvailability(task.getAssignedTo(), true);
        } else if (task instanceof CleanupTask) {
            setTeamAvailability(task.getAssignedTo(), true);
        }

        tasks.remove(task);
        saveAllTasks();
    }

    private void setInspectorAvailability(String identifier, boolean available) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return;
        }
        inspectorManager.loadAllInspectors();
        List<Inspector> inspectors = inspectorManager.getAllInspectors();
        boolean changed = false;
        for (Inspector inspector : inspectors) {
            if (inspector.getInspectorID().equalsIgnoreCase(identifier.trim())
                    || inspector.getName().equalsIgnoreCase(identifier.trim())) {
                inspector.setAvailable(available);
                changed = true;
            }
        }
        if (changed) {
            fileManager.updateInspector(inspectors);
            inspectorManager.loadAllInspectors();
        }
    }

    private void setTeamAvailability(String identifier, boolean available) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return;
        }
        List<CleaningTeam> teams = teamManager.getAllTeams();
        boolean changed = false;
        for (CleaningTeam team : teams) {
            if (team.getTeamID().equalsIgnoreCase(identifier.trim())
                    || team.getTeamName().equalsIgnoreCase(identifier.trim())) {
                team.setAvailable(available);
                changed = true;
            }
        }
        if (changed) {
            fileManager.updateTeams(teams);
        }
    }
}