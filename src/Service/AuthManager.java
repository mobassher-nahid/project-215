package Service;

import model.CleaningTeam;
import model.Inspector;

public class AuthManager {

    public static final String MANAGER = "MANAGER";
    public static final String INSPECTOR = "INSPECTOR";
    public static final String CLEANUP_TEAM = "CLEANUP_TEAM";

    // Manager account
    private final String managerUsername = "admin";
    private final String managerPassword = "admin123";

    // Current login information
    private boolean isAuthenticated = false;
    private String currentRole;
    private String currentUserID;
    private String currentUsername;

    // ---------- LOGIN ----------

    // Manager login
    public boolean loginManager(String username, String password) {

        logout();

        if (!isInputOk(username, password)) {
            return false;
        }

        if (managerUsername.equals(username.trim())
                && managerPassword.equals(password)) {

            setSession(MANAGER, "ADMIN", username.trim());
            return true;
        }

        return false;
    }

    // Inspector login
    public boolean loginInspector(String username, String password,
            InspectorManager inspectorManager) {

        logout();

        if (!isInputOk(username, password) || inspectorManager == null) {
            return false;
        }

        for (Inspector inspector : inspectorManager.getAllInspectors()) {

            if (username.trim().equals(inspector.getUsername())
                    && password.equals(inspector.getPassword())) {

                setSession(INSPECTOR,
                        inspector.getInspectorID(),
                        username.trim());
                return true;
            }
        }

        return false;
    }

    // Cleanup Team login
    public boolean loginCleanupTeam(String username, String password,
            TeamManager teamManager) {

        logout();

        if (!isInputOk(username, password) || teamManager == null) {
            return false;
        }

        for (CleaningTeam team : teamManager.getAllTeams()) {

            if (username.trim().equals(team.getUsername())
                    && password.equals(team.getPassword())) {

                setSession(CLEANUP_TEAM,
                        team.getTeamID(),
                        username.trim());
                return true;
            }
        }

        return false;
    }

    // ---------- SESSION ----------

    private void setSession(String role, String userID, String username) {
        isAuthenticated = true;
        currentRole = role;
        currentUserID = userID;
        currentUsername = username;
    }

    // Username/password null ba empty hole false
    private boolean isInputOk(String username, String password) {
        return username != null
                && password != null
                && !username.trim().isEmpty()
                && !password.isEmpty();
    }

    public void logout() {
        isAuthenticated = false;
        currentRole = null;
        currentUserID = null;
        currentUsername = null;
    }

    // ---------- GETTERS ----------

    public boolean isAuthenticated() {
        return isAuthenticated;
    }

    public String getCurrentRole() {
        return currentRole;
    }

    public String getCurrentUserID() {
        return currentUserID;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public boolean isManager() {
        return MANAGER.equals(currentRole);
    }

    public boolean isInspector() {
        return INSPECTOR.equals(currentRole);
    }

    public boolean isCleanupTeam() {
        return CLEANUP_TEAM.equals(currentRole);
    }
}