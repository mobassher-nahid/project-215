package model;

public class CleaningTeam implements Assignable {

    private String teamID;
    private String teamName;
    private String contactNumber;
    private String assignedWard;
    private boolean available;

    // Shared team login credentials
    private String username;
    private String password;

    public CleaningTeam() {

    }

    // Existing constructor (kept for compatibility)
    public CleaningTeam(String teamID, String teamName,
            String contactNumber, String assignedWard,
            boolean available,String username, String password) {

        this.teamID = teamID;
        this.teamName = teamName;
        this.contactNumber = contactNumber;
        this.assignedWard = assignedWard;
        this.available = available;
        this.username = username;
        this.password = password;
    }

    public String getTeamID() {
        return teamID;
    }

    public void setTeamID(String teamID) {
        this.teamID = teamID;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    @Override
    public String getAssignedWard() {
        return assignedWard;
    }

    public void setAssignedWard(String assignedWard) {
        this.assignedWard = assignedWard;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    // Username getter and setter
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // Password getter and setter
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}