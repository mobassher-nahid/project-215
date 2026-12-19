package gui;

import Service.ReportManager;
import Service.TaskManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import model.CleanupTask;
import model.InspectionTask;
import model.Report;
import model.Task;

public class DashboardPanel extends JPanel {

    private final ReportManager reportManager;
    private final TaskManager taskManager;

    private final JLabel lblTotalReports = new JLabel("Reports: 0");
    private final JLabel lblPendingInsp = new JLabel("Pending Insp: 0");
    private final JLabel lblActiveClean = new JLabel("Active Clean: 0");
    private final JLabel lblCompleted = new JLabel("Completed: 0");
    private final JLabel lblOverdue = new JLabel("Overdue: 0");
    private final JLabel lblRepeated = new JLabel("Repeated Areas: None");

    private final DefaultTableModel overdueModel;

    public DashboardPanel(ReportManager reportManager, TaskManager taskManager) {
        this.reportManager = reportManager;
        this.taskManager = taskManager;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Summary"));
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> refreshData());

        statsPanel.add(lblTotalReports);
        statsPanel.add(lblPendingInsp);
        statsPanel.add(lblActiveClean);
        statsPanel.add(lblCompleted);
        statsPanel.add(lblOverdue);
        statsPanel.add(btnRefresh);

        JPanel topWrapper = new JPanel(new BorderLayout(4, 4));
        topWrapper.add(statsPanel, BorderLayout.NORTH);

        JPanel repPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        repPanel.add(lblRepeated);
        topWrapper.add(repPanel, BorderLayout.SOUTH);

        add(topWrapper, BorderLayout.NORTH);

        overdueModel = new DefaultTableModel(
                new String[]{"Task ID", "Type", "Report ID", "Assigned To", "Status", "Deadline"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable overdueTable = new JTable(overdueModel);
        JScrollPane scrollPane = new JScrollPane(overdueTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Overdue Tasks"));
        add(scrollPane, BorderLayout.CENTER);

        Timer timer = new Timer(10000, e -> {
            if (isShowing()) {
                refreshData();
            }
        });
        timer.start();

        refreshData();
    }

    public final void refreshData() {
        List<Report> reports = reportManager.getAllReports();
        List<InspectionTask> inspTasks = taskManager.getInspectionTasks();
        List<CleanupTask> cleanTasks = taskManager.getCleanupTasks();
        List<Task> overdueTasks = taskManager.getOverdueTasks();

        int pendingInsp = 0;
        for (InspectionTask t : inspTasks) {
            if ("PENDING".equalsIgnoreCase(t.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(t.getStatus())) {
                pendingInsp++;
            }
        }

        int activeClean = 0;
        for (CleanupTask t : cleanTasks) {
            if ("PENDING".equalsIgnoreCase(t.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(t.getStatus())) {
                activeClean++;
            }
        }

        int completedCount = 0;
        for (Report r : reports) {
            if ("COMPLETED".equalsIgnoreCase(r.getStatus())) {
                completedCount++;
            }
        }

        Map<String, Integer> areaCount = new HashMap<>();
        for (Report r : reports) {
            String key = r.getArea().toLowerCase();
            areaCount.put(key, areaCount.getOrDefault(key, 0) + 1);
        }
        StringBuilder repeated = new StringBuilder();
        for (Map.Entry<String, Integer> entry : areaCount.entrySet()) {
            if (entry.getValue() > 1) {
                if (repeated.length() > 0) {
                    repeated.append(", ");
                }
                repeated.append(entry.getKey()).append(" (").append(entry.getValue()).append(")");
            }
        }

        lblTotalReports.setText("Reports: " + reports.size());
        lblPendingInsp.setText("Pending Insp: " + pendingInsp);
        lblActiveClean.setText("Active Clean: " + activeClean);
        lblCompleted.setText("Completed: " + completedCount);
        lblOverdue.setText("Overdue: " + overdueTasks.size());
        lblRepeated.setText("Repeated Areas: " + (repeated.length() == 0 ? "None" : repeated.toString()));

        overdueModel.setRowCount(0);
        for (Task t : overdueTasks) {
            overdueModel.addRow(new Object[]{
                    t.getTaskID(), t.getTaskType(), t.getReportID(), t.getAssignedTo(), t.getStatus(), t.getDeadline()
            });
        }
    }
}