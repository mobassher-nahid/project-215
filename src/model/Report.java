
package model;


public class Report {
    private String reportID;
    private String location;
    private String area;
    private String description;
    private String priority;
    private String status;
    private String reportedBy;
    
    public Report (){
        
    }
    
    public Report(String reportID, String location, String area, String description, String priority, String status , String reportedBy){
        this.reportID=reportID;
        this.location=location;
        this.area=area;
        this.description=description;
        this.priority=priority;
        this.status=status;
        this.reportedBy=reportedBy;
        
    }
    
    public String getReportID(){
        return reportID;
    }
    public void setReportID(String reportID){
        this.reportID=reportID;
    }
    public String getLocation(){
        return location;
    }
    public void setLocation(String location){
        this.location=location;
    }
    public String getArea(){
        return area;
    }
    public void setArea(String area){
        this.area=area;
    }
    public String getDescription(){
        return description;
    }
    public void setDescription(String description){
        this.description=description;
    }
    
        public String getPriority(){
        return priority;
    }
    public void setPriority(String priority){
        this.priority=priority;
    }
    
        public String getStatus(){
        return status;
    }
    public void setStatus(String status){
        this.status=status;
    }
    
        public String getReportedBy(){
        return reportedBy;
    }
    public void setReportedBy(String reportedBy){
        this.reportedBy=reportedBy;
    }
    
    public void updateReport(String location,String area,String description){
        this.location=location;
        this.area=area;
        this.description=description;
    }
    
    @Override
    public String toString(){
        return reportID + " " + location + " " + area + " " + priority + " " + status;
    }
    
  
    
}
