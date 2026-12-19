
package model;

import java.time.LocalDate;
public abstract class Task {
    private String taskID;
    private String reportID;
    private String assignedTo;
    private String status;
    private LocalDate deadline;
 
    
    public Task(){
        
    }
    
    public Task(String taskID,String reportID,String assignedTo, String status,LocalDate deadline){
      this.taskID = taskID;
        this.reportID=reportID;
        this.assignedTo=assignedTo;
        this.status=status;
        this.deadline=deadline;
    }
    
    public String getTaskID(){
        return taskID;
    }
    public void setTaskID(String taskID){
        this.taskID=taskID;
    }
    
    public String getReportID(){
        return reportID;
    }
    public void setReportID(String reportID){
        this.reportID=reportID;
    }  
    
    public String getAssignedTo(){
        return assignedTo;
    }
    public void setAssignedTo(String assignedTo){
        this.assignedTo=assignedTo;
    }   
    
    public String getStatus(){
        return status;
    }
    public void setStatus(String status){
        this.status=status;
    }
    
    public LocalDate getDeadline(){
        return deadline;
    }
    public void setDeadline(LocalDate deadline){
        this.deadline=deadline;
    }
    
    public void startTask(){
        if("PENDING".equals(status)){
        this.status = "IN_PROGRESS";
        }
    }
    public void completeTask(){
        if("IN_PROGRESS".equals(status)){
        this.status="COMPLETED";
        }
    }
    
    public boolean isOverdue(){
        return deadline != null
        && LocalDate.now().isAfter(deadline)
        && !"COMPLETED".equals(status);
    }
    
    @Override
    public String toString(){
       return "Task ID : " + taskID + "\nReport ID : " + reportID + "\nAssigned To : " + assignedTo + "\nStatus : "+ status + "\nDeadline : " +deadline;
    }
    
    public abstract void performTask();
    public abstract String getTaskType();
}
