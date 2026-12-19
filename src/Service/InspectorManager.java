
package Service;

import exception.TaskException;
import filehandling.FileManager;
import java.util.ArrayList;
import java.util.List;
import model.Inspector;
import model.Task;

import model.Inspector;

import exception.TaskException;

public class InspectorManager {

    private FileManager fileManager;
    private List<Inspector> inspectors;

    public InspectorManager() {
        this.fileManager = new FileManager();
        this.inspectors = new ArrayList<>();
        loadAllInspectors();
    }

    // Add new Inspector with login credentials
    public void addInspector(String name, String phone,
            String assignedWard, String username, String password) {

        if (!isTextOk(name) || !isTextOk(phone)
                || !isTextOk(assignedWard)
                || !isTextOk(username) || !isTextOk(password)) {

            throw new IllegalArgumentException(
                    "Fields cannot be empty or contain commas."
            );
        }

        if (isUsernameExists(username)) {
            throw new IllegalArgumentException(
                    "Username already exists!"
            );
        }

        String id = fileManager.generateInspectorID();

        Inspector inspector = new Inspector(
                id,
                name.trim(),
                phone.trim(),
                assignedWard.trim(),
                true,
                username.trim(),
                password.trim()
        );

        inspectors.add(inspector);
        saveAllInspectors();
    }

    // Check duplicate username
    public boolean isUsernameExists(String username) {

        if (username == null) {
            return false;
        }

        for (Inspector inspector : inspectors) {

            if (username.trim().equalsIgnoreCase(
                    inspector.getUsername())) {

                return true;
            }
        }

        return false;
    }

    // Get Inspector by ID
    public Inspector getInspectorByID(String inspectorID) {

        if (inspectorID == null) {
            return null;
        }

        for (Inspector inspector : inspectors) {

            if (inspector.getInspectorID().equalsIgnoreCase(
                    inspectorID.trim())) {

                return inspector;
            }
        }

        return null;
    }

    // Get all Inspectors
    public List<Inspector> getAllInspectors() {
        return new ArrayList<>(inspectors);
    }

    // Get available Inspectors
    public List<Inspector> getAvailableInspectors() {

        List<Inspector> available = new ArrayList<>();

        for (Inspector inspector : inspectors) {

            if (inspector.isAvailable()) {
                available.add(inspector);
            }
        }

        return available;
    }

    // Update Inspector information
    public boolean updateInspector(String inspectorID,
            String name, String phone,
            String assignedWard, boolean available) {

        Inspector inspector = getInspectorByID(inspectorID);

        if (inspector == null) {
            return false;
        }

        if (name != null && !name.trim().isEmpty()) {
            inspector.setName(name.trim());
        }

        if (phone != null && !phone.trim().isEmpty()) {
            inspector.setPhone(phone.trim());
        }

        if (assignedWard != null && !assignedWard.trim().isEmpty()) {
            inspector.setAssignedWard(assignedWard.trim());
        }

        inspector.setAvailable(available);

        saveAllInspectors();

        return true;
    }

    // Set Inspector availability
    public void setAvailability(String inspectorID, boolean available) {

        Inspector inspector = getInspectorByID(inspectorID);

        if (inspector != null) {
            inspector.setAvailable(available);
            saveAllInspectors();
        }
    }

    // Delete Inspector
    public void deleteInspector(String inspectorID) throws TaskException {

        Inspector inspector = getInspectorByID(inspectorID);

        if (inspector == null) {
            throw new TaskException("Inspector not found!");
        }

        List<Task> tasks = fileManager.readTasks();

        for (Task task : tasks) {

            boolean isSameAssignee =
                    inspector.getInspectorID().equalsIgnoreCase(task.getAssignedTo())
                    || inspector.getName().equalsIgnoreCase(task.getAssignedTo());

            boolean isActiveTask =
                    "PENDING".equalsIgnoreCase(task.getStatus())
                    || "IN_PROGRESS".equalsIgnoreCase(task.getStatus());

            if (isSameAssignee && isActiveTask) {
                throw new TaskException(
                        "Cannot delete inspector with active task: "
                        + task.getTaskID()
                );
            }
        }

        inspectors.remove(inspector);
        saveAllInspectors();
    }

    // Save all Inspectors
    public void saveAllInspectors() {
        fileManager.updateInspector(inspectors);
    }

    // Load all Inspectors
    public void loadAllInspectors() {

        List<Inspector> loaded = fileManager.readInspector();

        this.inspectors = loaded != null
                ? loaded
                : new ArrayList<>();
    }

    // Validate text fields
    private boolean isTextOk(String text) {

        return text != null
                && !text.trim().isEmpty()
                && !text.contains(",");
    }
}
