package Service;

import exception.TaskException;
import filehandling.FileManager;
import java.util.ArrayList;
import java.util.List;
import model.CleaningTeam;
import model.Task;

public class TeamManager {

    private FileManager fileManager;

    public TeamManager() {
        this.fileManager = new FileManager();
    }

    // Add new Cleaning Team with login credentials
    public boolean addTeam(String teamName, String contactNumber,
            String assignedWard, String username, String password) {

        if (!isTextOk(teamName)
                || !isTextOk(contactNumber)
                || !isTextOk(assignedWard)
                || !isTextOk(username)
                || !isTextOk(password)) {

            throw new IllegalArgumentException(
                    "Fields cannot be empty or contain commas."
            );
        }

        if (isUsernameExists(username)) {
            throw new IllegalArgumentException(
                    "Username already exists!"
            );
        }

        String teamID = fileManager.generateTeamID();

        CleaningTeam team = new CleaningTeam(
                teamID,
                teamName.trim(),
                contactNumber.trim(),
                assignedWard.trim(),
                true,
                username.trim(),
                password.trim()
        );

        return fileManager.saveTeam(team);
    }

    // Check duplicate username
    public boolean isUsernameExists(String username) {

        if (username == null) {
            return false;
        }

        for (CleaningTeam team : getAllTeams()) {

            if (team.getUsername() != null
                    && username.trim().equalsIgnoreCase(
                            team.getUsername())) {

                return true;
            }
        }

        return false;
    }

    // Get all Teams
    public List<CleaningTeam> getAllTeams() {
        return fileManager.readTeams();
    }

    // Get Team by ID
    public CleaningTeam getTeamByID(String teamID) {

        if (teamID == null || teamID.trim().isEmpty()) {
            return null;
        }

        for (CleaningTeam team : getAllTeams()) {

            if (teamID.trim().equals(team.getTeamID())) {
                return team;
            }
        }

        return null;
    }

    // Get available Teams
    public List<CleaningTeam> getAvailableTeams() {

        List<CleaningTeam> availableTeams = new ArrayList<>();

        for (CleaningTeam team : getAllTeams()) {

            if (team.isAvailable()) {
                availableTeams.add(team);
            }
        }

        return availableTeams;
    }

    // Update Team information
    public boolean updateTeam(String teamID, String teamName,
            String contactNumber, String assignedWard) {

        if (teamID == null || teamID.trim().isEmpty()) {
            throw new IllegalArgumentException("Team ID cannot be empty.");
        }

        if (!isTextOk(teamName)
                || !isTextOk(contactNumber)
                || !isTextOk(assignedWard)) {

            throw new IllegalArgumentException(
                    "Fields cannot be empty or contain commas."
            );
        }

        List<CleaningTeam> teams = getAllTeams();

        for (CleaningTeam team : teams) {

            if (teamID.trim().equals(team.getTeamID())) {

                team.setTeamName(teamName.trim());
                team.setContactNumber(contactNumber.trim());
                team.setAssignedWard(assignedWard.trim());

                return fileManager.updateTeams(teams);
            }
        }

        return false;
    }

    // Set Team availability
    public boolean setAvailability(String teamID,
            boolean available) throws TaskException {

        if (teamID == null || teamID.trim().isEmpty()) {
            return false;
        }

        CleaningTeam target = getTeamByID(teamID);

        if (target == null) {
            return false;
        }

        if (available && (hasActiveTask(target.getTeamID())
                || hasActiveTask(target.getTeamName()))) {

            throw new TaskException(
                    "Cannot mark team available while an active task is assigned."
            );
        }

        List<CleaningTeam> teams = getAllTeams();

        for (CleaningTeam team : teams) {

            if (teamID.trim().equals(team.getTeamID())) {

                team.setAvailable(available);

                return fileManager.updateTeams(teams);
            }
        }

        return false;
    }

    // Delete Team
    public boolean deleteTeam(String teamID) throws TaskException {

        if (teamID == null || teamID.trim().isEmpty()) {
            return false;
        }

        CleaningTeam team = getTeamByID(teamID);

        if (team == null) {
            return false;
        }

        if (hasActiveTask(team.getTeamID())
                || hasActiveTask(team.getTeamName())) {

            throw new TaskException(
                    "Cannot delete team that has an active task."
            );
        }

        List<CleaningTeam> teams = getAllTeams();

        boolean removed = teams.removeIf(
                item -> teamID.trim().equals(item.getTeamID())
        );

        if (removed) {
            return fileManager.updateTeams(teams);
        }

        return false;
    }

    // Check active task
    private boolean hasActiveTask(String identifier) {

        if (identifier == null || identifier.trim().isEmpty()) {
            return false;
        }

        List<Task> tasks = fileManager.readTasks();

        if (tasks == null) {
            return false;
        }

        for (Task task : tasks) {

            boolean matchesAssignee =
                    identifier.trim().equalsIgnoreCase(task.getAssignedTo());

            boolean isActive =
                    "PENDING".equalsIgnoreCase(task.getStatus())
                    || "IN_PROGRESS".equalsIgnoreCase(task.getStatus());

            if (matchesAssignee && isActive) {
                return true;
            }
        }

        return false;
    }

    // Validate text fields
    private boolean isTextOk(String text) {

        return text != null
                && !text.trim().isEmpty()
                && !text.contains(",");
    }
}