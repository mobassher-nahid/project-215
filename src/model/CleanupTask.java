
package model;

import java.time.LocalDate;
public class CleanupTask extends Task {
    private String actionTaken;
    private String remarks;
    private boolean verified;
    
    public CleanupTask(String taskID,String reportID,String assignedTo,String status,LocalDate deadline, String actionTaken,String remarks,boolean verified){
        super(taskID,reportID,assignedTo,status,deadline);
        this.actionTaken=actionTaken;
        this.remarks=remarks;
        this.verified=verified;
    }

    public String getActionTaken() {
        return actionTaken;
    }

    public void setActionTaken(String actionTaken) {
        this.actionTaken = actionTaken;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }
    
    @Override
    public void performTask(){
        System.out.println("Performing cleanup activity...");
    }
    
    @Override
    public String getTaskType(){
        return "CLEANUP";
    } 
    
    public void submitCleanupResult( String actionTaken,String remarks){
        this.actionTaken=actionTaken;
        this.remarks=remarks;
    }
    
    public void verifyCleanup(boolean verified){
        this.verified=verified;
    }
    
private String sanitizeCsv(String value) {
        return value == null ? "" : value.replace(",", ";").replace("\n", " ").replace("\r", " ").trim();
    }

    @Override
    public String toString() {
        return getTaskType() + "," +
               sanitizeCsv(getTaskID()) + "," +
               sanitizeCsv(getReportID()) + "," +
               sanitizeCsv(getAssignedTo()) + "," +
               sanitizeCsv(getStatus()) + "," +
               getDeadline() + "," +
               sanitizeCsv(actionTaken) + "," +
               sanitizeCsv(remarks) + "," +
               verified;
    }
}
