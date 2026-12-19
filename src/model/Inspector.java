package model;

public class Inspector implements Assignable {

    private String inspectorID;
    private String name;
    private String phone;
    private String assignedWard;
    private boolean available;

    // Login credentials
    private String username;
    private String password;

    public Inspector() {

    }

    // Existing constructor (kept for compatibility)
    public Inspector(String inspectorID, String name, String phone,
            String assignedWard, boolean available, String username, String password) {

        this.inspectorID = inspectorID;
        this.name = name;
        this.phone = phone;
        this.assignedWard = assignedWard;
        this.available = available;
        this.username = username;
        this.password = password;
    }

    public String getInspectorID() {
        return inspectorID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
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
    
    public void setInspectorID(String inspectorID) {
    this.inspectorID = inspectorID;
}
}