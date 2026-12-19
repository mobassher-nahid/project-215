
package filehandling;

import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.time.LocalDate;
import model.Report;
import model.Inspector;
import model.CleaningTeam;
import model.CleanupTask;
import model.InspectionTask;
import model.Task;

public class FileManager {
    
    
    /*Report part*/
    
    public String generateReportID(){
        int lastID=0;
        try{
            File file=new File("reports.txt");
            if(file.exists()){
                BufferedReader br= new BufferedReader(new FileReader(file));
                
                String line;
                while ((line =br.readLine())!=null){
                  if (line.trim().isEmpty()) {
                        continue;
                    }  
                    String data[]=line.split(",");
                    String id= data[0];
                    int number= Integer.parseInt(id.substring(1));
                    if(number>lastID){
                        lastID=number;
                        
                    }
                }
                br.close();
            }
        }
        
        //check NumberFormatException**
        
        catch(IOException | NumberFormatException e){
            System.out.println("Error Reading reports"+e.getMessage());
        }
        lastID++;
        return String.format("R%03d", lastID);
    }
     
    public void saveReport(Report report){
        try{
            FileWriter fw= new FileWriter("reports.txt",true);
            BufferedWriter bw=new BufferedWriter(fw);
            
            bw.write(
            
                    report.getReportID()+","+
                    report.getLocation()+","+
                    report.getArea()+","+
                    report.getDescription()+","+
                    report.getPriority()+","+
                    report.getStatus()+","+
                    report.getReportedBy()
            );
            
            bw.newLine();
            bw.close();
            
            
        }
        catch(IOException e){
            System.out.println("Error Saving report :"+e.getMessage());
        }
    }
   
    public List<Report>readReports(){
        List<Report>reports= new ArrayList<>();
        try{
            File file =new File ("reports.txt");
            if(!file.exists()){
                return reports;
            }
            BufferedReader br= new BufferedReader( new FileReader(file));
            String line;
            
            while((line=br.readLine())!=null){
                
            // Check ***    
                if(line.trim().isEmpty()){
                    continue;
                }
                
                String data []= line.split(",",-1) ;
                
            if (data.length != 7) {
                continue;
            }
                Report report =new Report(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5],
                        data[6] 
                    );
                reports.add(report);
                
            }
            br.close();
        }
        catch(IOException e)
                {
                    System.out.println("Error Reading report :"+e.getMessage());
                }
        return reports;
    }
    
    public boolean updateReports(List<Report> reports){
        
        try{
            FileWriter fw= new FileWriter("reports.txt",false);
            BufferedWriter bw =new BufferedWriter(fw);
            for(Report report :reports){
                bw.write(
                        report.getReportID()+","+
                        report.getLocation()+","+
                        report.getArea()+","+
                        report.getDescription()+","+
                        report.getPriority()+","+
                        report.getStatus()+","+
                        report.getReportedBy()
                );
                bw.newLine();
            }
            bw.close();
            return true;
        }
        catch(IOException e){
            System.out.println("Error Updating Reports: "+e.getMessage());
            return false;
        }
        
        
    }
    
    /*Inspector Part */
    
    public String generateInspectorID(){
        int lastID=0;
        try{
            File file=new File("inspector.txt");
            if(file.exists()){
                BufferedReader br= new BufferedReader(new FileReader(file));
                
                String line;
                while ((line =br.readLine())!=null){
                  if (line.trim().isEmpty()) {
                        continue;
                    }  
                    String data[]=line.split(",");
                    String id= data[0];
                    int number= Integer.parseInt(id.substring(1));
                    if(number>lastID){
                        lastID=number;
                        
                    }
                }
                br.close();
            }
        }
        
        //check NumberFormatException**
        
        catch(IOException | NumberFormatException e){
            System.out.println("Error Reading reports"+e.getMessage());
        }
        lastID++;
        return String.format("I%03d", lastID);
    }
    
  public void SaveInspector(Inspector inspector) {

    try (BufferedWriter writer = new BufferedWriter(new FileWriter("inspector.txt", true))) {

        writer.write(
                inspector.getInspectorID() + ","
                + inspector.getName() + ","
                + inspector.getPhone() + ","
                + inspector.getAssignedWard() + ","
                + inspector.isAvailable() + ","
                + inspector.getUsername() + ","
                + inspector.getPassword()
        );

        writer.newLine();

    } catch (IOException e) {
        System.out.println("Error saving inspector: " + e.getMessage());
    }
}
    
    
public List<Inspector> readInspector() {

    List<Inspector> inspectors = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader("inspector.txt"))) {

        String line;

        while ((line = reader.readLine()) != null) {

            String[] data = line.split(",", -1);

            if (data.length == 7) {

                Inspector inspector = new Inspector();

                inspector.setInspectorID(data[0]);
                inspector.setName(data[1]);
                inspector.setPhone(data[2]);
                inspector.setAssignedWard(data[3]);
                inspector.setAvailable(Boolean.parseBoolean(data[4]));
                inspector.setUsername(data[5]);
                inspector.setPassword(data[6]);

                inspectors.add(inspector);
            }
        }

    } catch (IOException e) {
        System.out.println("Error reading inspectors: " + e.getMessage());
    }

    return inspectors;
}
    
  public void updateInspector(List<Inspector> inspectors) {

    try (BufferedWriter writer = new BufferedWriter(new FileWriter("inspector.txt"))) {

        for (Inspector inspector : inspectors) {

            writer.write(
                    inspector.getInspectorID() + ","
                    + inspector.getName() + ","
                    + inspector.getPhone() + ","
                    + inspector.getAssignedWard() + ","
                    + inspector.isAvailable() + ","
                    + inspector.getUsername() + ","
                    + inspector.getPassword()
            );

            writer.newLine();
        }

    } catch (IOException e) {
        System.out.println("Error updating inspectors: " + e.getMessage());
    }
}
    /* Team Part*/
    
    
    public String generateTeamID(){
        int lastID=0;
        try{
            File file=new File("Team.txt");
            if(file.exists()){
                BufferedReader br= new BufferedReader(new FileReader(file));
                
                String line;
                while ((line =br.readLine())!=null){
                  if (line.trim().isEmpty()) {
                        continue;
                    }  
                    String data[]=line.split(",");
                    String id= data[0];
                    int number= Integer.parseInt(id.substring(1));
                    if(number>lastID){
                        lastID=number;
                        
                    }
                }
                br.close();
            }
        }
        
        //check NumberFormatException**
        
        catch(IOException | NumberFormatException e){
            System.out.println("Error Reading Teams"+e.getMessage());
        }
        lastID++;
        return String.format("Tm%03d", lastID);
    }
    
    
    
  public boolean saveTeam(CleaningTeam team) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter("Team.txt", true))) {
        writer.write(
                team.getTeamID() + ","
                + team.getTeamName() + ","
                + team.getContactNumber() + ","
                + team.getAssignedWard() + ","
                + team.isAvailable() + ","
                + team.getUsername() + ","
                + team.getPassword()
        );
        writer.newLine();
        return true;
    } catch (IOException e) {
        System.out.println("Error saving team: " + e.getMessage());
        return false;
    }
}
    
   public List<CleaningTeam> readTeams() {

    List<CleaningTeam> teams = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new FileReader("Team.txt"))) {

        String line;

        while ((line = reader.readLine()) != null) {

            String[] data = line.split(",", -1);

            if (data.length >= 5) {

                CleaningTeam team = new CleaningTeam();

                team.setTeamID(data[0]);
                team.setTeamName(data[1]);
                team.setContactNumber(data[2]);
                team.setAssignedWard(data[3]);
                team.setAvailable(Boolean.parseBoolean(data[4]));

                if (data.length >= 7) {
                    team.setUsername(data[5]);
                    team.setPassword(data[6]);
                }

                teams.add(team);
            }
        }

    } catch (IOException e) {
        System.out.println("Error reading teams: " + e.getMessage());
    }

    return teams;
}
    
   public boolean updateTeams(List<CleaningTeam> teams) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter("Team.txt"))) {
        for (CleaningTeam team : teams) {
            writer.write(
                    team.getTeamID() + ","
                    + team.getTeamName() + ","
                    + team.getContactNumber() + ","
                    + team.getAssignedWard() + ","
                    + team.isAvailable() + ","
                    + team.getUsername() + ","
                    + team.getPassword()
            );
            writer.newLine();
        }
        return true;
    } catch (IOException e) {
        System.out.println("Error updating teams: " + e.getMessage());
        return false;
    }
}
    
    public void saveHistory(String history) {

    try {
        FileWriter fw = new FileWriter("history.txt", true);
        BufferedWriter bw = new BufferedWriter(fw);

        bw.write(history);
        bw.newLine();

        bw.close();

    } catch (IOException e) {
        System.out.println("Error Saving History: " + e.getMessage());
    }
}
    
    public List<String> readHistory() {

    List<String> historyList = new ArrayList<>();

    try {
        File file = new File("history.txt");

        if (!file.exists()) {
            return historyList;
        }

        BufferedReader br = new BufferedReader(new FileReader(file));

        String line;

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty()) {
                continue;
            }

            historyList.add(line);
        }

        br.close();

    } catch (IOException e) {
        System.out.println("Error Reading History: " + e.getMessage());
    }

    return historyList;
}
    
      //Romim
    public String generateTaskID() {
        int lastID = 0;

        try {
            File file = new File("tasks.txt");

            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));

                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }

                    String[] data = line.split(",", -1);
                    if (data.length < 2) {
                        continue;
                    }

                    String id = data[1].trim();
                    String digitsOnly = id.replaceAll("\\D+", "");
                    if (digitsOnly.isEmpty()) {
                        continue;
                    }

                    int number = Integer.parseInt(digitsOnly);
                    if (number > lastID) {
                        lastID = number;
                    }
                }

                br.close();
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error Reading tasks : " + e.getMessage());
        }

        lastID++;
        return String.format("Ts%03d", lastID);
    }
    
    //Romim
    public void saveTasks(List<Task> tasks) {
    try {
        BufferedWriter bw = new BufferedWriter(new FileWriter("tasks.txt"));

        for (Task task : tasks) {
            bw.write(task.toString());
            bw.newLine();
        }

        bw.close();

    } catch (IOException e) {
        System.out.println("Error saving tasks: " + e.getMessage());
      }
    }
    
    
    //Romim
    // This method reads task data from tasks.txt and returns all tasks as a list.
    //readTasks() is needed because task data is being permanently saved in the tasks.txt file in your project.
    public List<Task> readTasks() {
    // Create a list to store all tasks.
    List<Task> tasks = new ArrayList<>();

    try {
        // Create a File object for tasks.txt.
        File file = new File("tasks.txt");

        // Check whether the file exists.
        if (!file.exists()) {
            return tasks;
        }

        // Open the file for reading.
        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;

        // Read the file line by line.
        while ((line = br.readLine()) != null) {

            // Skip empty lines.
            if (line.trim().isEmpty()) {
                continue;
            }

            // Split the line into separate fields.
            String data[] = line.split(",", -1);

            // Check whether the task is an InspectionTask.
            if (data[0].equals("INSPECTION")) {

                // Check whether the data contains exactly 10 fields.
                if (data.length != 10) {
                    continue;
                }

                // Create an InspectionTask object using the file data.
                InspectionTask task = new InspectionTask(
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    LocalDate.parse(data[5]),
                    data[6],
                    data[7],
                    data[8],
                    data[9]
                );

                // Add the InspectionTask to the task list.
                tasks.add(task);

            // Check whether the task is a CleanupTask.
            } else if (data[0].equals("CLEANUP")) {

                // Check whether the data contains exactly 9 fields.
                if (data.length != 9) {
                    continue;
                }

                // Create a CleanupTask object using the file data.
                CleanupTask task = new CleanupTask(
                    data[1],
                    data[2],
                    data[3],
                    data[4],
                    LocalDate.parse(data[5]),
                    data[6],
                    data[7],
                    Boolean.parseBoolean(data[8])
                );

                // Add the CleanupTask to the task list.
                tasks.add(task);
            }
        }

        // Close the file reader.
        br.close();

    } catch (IOException | RuntimeException e) {

        // Display an error message if reading fails.
        System.out.println("Error Reading tasks: " + e.getMessage());
    }

    // Return the list containing all loaded tasks.
      return tasks;
   }

}


