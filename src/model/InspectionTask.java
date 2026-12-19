
package model;

import java.time.LocalDate;
public class InspectionTask extends Task{
   private String siteCondition;
   private String larvaeFound;
   private String requiredAction;
   private String remarks;
   
   public InspectionTask(String taskID,String reportID,String assignedTo,String status,LocalDate deadline,String siteCondition,String larvaeFound,String requiredAction,String remarks){
       super(taskID,reportID,assignedTo,status,deadline);
       this.siteCondition=siteCondition;
       this.larvaeFound=larvaeFound;
       this.requiredAction=requiredAction;
       this.remarks=remarks;
   }
   
    public String getSiteCondition(){
        return siteCondition;
    }
    public void setSiteCondition(String siteCondition){
        this.siteCondition=siteCondition;
    }
    
    public String getLarvaeFound(){
        return larvaeFound;
    }
    public void setLarvaeFound(String larvaeFound){
        this.larvaeFound=larvaeFound;
    }
    
    public String getRequiredAction(){
        return requiredAction;
    }
    public void setRequiredAction(String requiredAction){
        this.requiredAction=requiredAction;
    }
    
    public String getRemarks(){
        return remarks;
    }
    public void setRemarks(String remarks){
        this.remarks=remarks;
    }
    
    
    @Override
    public void performTask() {
    System.out.println("Inspecting the reported site...");
    }
    
    @Override
    public String getTaskType() {
    return "INSPECTION";
    }
    
    public void submitInspectionResult(String siteCondition,String larvaeFound,String requiredAction,String remarks){
        this.siteCondition=siteCondition;
        this.larvaeFound=larvaeFound;
        this.requiredAction=requiredAction;
        this.remarks=remarks;
        /*`submitInspectionResult()` does not save data to a file by itself. It only updates the object's fields. Saving data to a file will be the responsibility of the `FileManager` class.*/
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
               sanitizeCsv(siteCondition) + "," +
               sanitizeCsv(larvaeFound) + "," +
               sanitizeCsv(requiredAction) + "," +
               sanitizeCsv(remarks);
    }
}
