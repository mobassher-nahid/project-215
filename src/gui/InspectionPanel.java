package gui;

import Service.AuthManager;
import Service.InspectorManager;
import Service.ReportManager;
import Service.TaskManager;
import exception.TaskException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.InspectionTask;
import model.Inspector;
import model.Report;
import model.Task;

public class InspectionPanel extends JPanel {

    private final TaskManager taskManager;
    private final InspectorManager inspectorManager;
    private final AuthManager authManager;
    private final ReportManager reportManager;
    private final DefaultTableModel model;
    private final JTable table;

    private final JPanel assignRow = new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final JTextField tfReportId = new JTextField(7);
    private final JComboBox<String> cbInspector = new JComboBox<>();
    private final JTextField tfDeadline = new JTextField(LocalDate.now().plusDays(2).toString(), 9);

    private final JTextField tfSiteCond = new JTextField(8);
    private final JComboBox<String> cbLarvae = new JComboBox<>(new String[]{"YES", "NO", "NOT_CONFIRMED"});
    private final JTextField tfReqAction = new JTextField(8);
    private final JTextField tfRemarks = new JTextField(8);

    public InspectionPanel(TaskManager taskManager, InspectorManager inspectorManager, AuthManager authManager) {
        this(taskManager, inspectorManager, authManager, new ReportManager());
    }

    public InspectionPanel(TaskManager taskManager, InspectorManager inspectorManager,
                           AuthManager authManager, ReportManager reportManager) {
        this.taskManager = taskManager;
        this.inspectorManager = inspectorManager;
        this.authManager = authManager;
        this.reportManager = reportManager != null ? reportManager : new ReportManager();

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        model = new DefaultTableModel(
                new String[]{
                    "Task ID", "Report ID", "Inspector", "Status",
                    "Deadline", "Larvae", "Site Condition", "Action", "Remarks"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFieldsFromSelectedRow();
            }
        });

        assignRow.setBorder(BorderFactory.createTitledBorder("Assign Inspection (Manager)"));
        assignRow.add(new JLabel("Report ID:"));
        assignRow.add(tfReportId);
        assignRow.add(new JLabel("Available Inspector:"));
        assignRow.add(cbInspector);
        assignRow.add(new JLabel("Deadline (YYYY-MM-DD):"));
        assignRow.add(tfDeadline);

        JButton btnAssign = new JButton("Assign");
        btnAssign.addActionListener(e -> assignInspection());
        assignRow.add(btnAssign);

        JPanel workRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        workRow.setBorder(BorderFactory.createTitledBorder("Inspection Result & Status"));
        workRow.add(new JLabel("Site:"));
        workRow.add(tfSiteCond);
        workRow.add(new JLabel("Larvae:"));
        workRow.add(cbLarvae);
        workRow.add(new JLabel("Action:"));
        workRow.add(tfReqAction);
        workRow.add(new JLabel("Remarks:"));
        workRow.add(tfRemarks);

        JButton btnStart = new JButton("Start");
        JButton btnSubmit = new JButton("Submit Result");
        JButton btnComplete = new JButton("Complete");
        JButton btnRefresh = new JButton("Refresh");

        btnStart.addActionListener(e -> runOnSelected(id -> taskManager.startTask(id)));
        btnSubmit.addActionListener(e -> runOnSelected(id -> {
            taskManager.submitInspectionResult(
                    id,
                    tfSiteCond.getText().trim(),
                    (String) cbLarvae.getSelectedItem(),
                    tfReqAction.getText().trim(),
                    tfRemarks.getText().trim()
            );
            clearResultFields();
        }));
        btnComplete.addActionListener(e -> runOnSelected(id -> taskManager.completeTask(id)));
        btnRefresh.addActionListener(e -> refreshData());

        workRow.add(btnStart);
        workRow.add(btnSubmit);
        workRow.add(btnComplete);
        workRow.add(btnRefresh);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(assignRow);
        bottom.add(workRow);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshData();
    }

    @FunctionalInterface
    private interface TaskAction {
        void run(String id) throws TaskException;
    }

    // ---------- ROLE HELPERS ----------

    private boolean isOwnTask(Task t) {
        String me = authManager.getCurrentUserID();
        return me != null && t != null && me.equalsIgnoreCase(t.getAssignedTo());
    }

    // Manager sees all, Inspector sees only own, others see nothing
    private boolean canSee(Task t) {
        if (authManager.isManager()) {
            return true;
        }
        return authManager.isInspector() && isOwnTask(t);
    }

    private void applyRoleAccess() {
        assignRow.setVisible(authManager.isManager());
        revalidate();
        repaint();
    }

    // ---------- ACTIONS ----------

    private void assignInspection() {
        if (!authManager.isManager()) {
            JOptionPane.showMessageDialog(this, "Manager login required.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String reportId = tfReportId.getText().trim();
            if (reportId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Report ID cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Report report = reportManager.getReportById(reportId);
            if (report == null) {
                JOptionPane.showMessageDialog(this, "Report ID not found: " + reportId, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if ("COMPLETED".equalsIgnoreCase(report.getStatus())) {
                JOptionPane.showMessageDialog(this, "Report is already completed.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String selectedItem = (String) cbInspector.getSelectedItem();
            if (selectedItem == null || selectedItem.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No available inspector selected.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String inspectorId = selectedItem.split(" - ")[0].trim();

            LocalDate deadline;
            try {
                deadline = LocalDate.parse(tfDeadline.getText().trim());
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid deadline format. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            taskManager.addInspectionTask(
                    reportId,
                    inspectorId,
                    "PENDING",
                    deadline,
                    "",
                    "NOT_CONFIRMED",
                    "",
                    ""
            );
            tfReportId.setText("");
            refreshData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearResultFields() {
        tfSiteCond.setText("");
        cbLarvae.setSelectedItem("NOT_CONFIRMED");
        tfReqAction.setText("");
        tfRemarks.setText("");
    }

    private void populateFieldsFromSelectedRow() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        String taskId = String.valueOf(model.getValueAt(r, 0));
        if (taskManager.getTaskByID(taskId) instanceof InspectionTask t) {
            tfSiteCond.setText(t.getSiteCondition() != null ? t.getSiteCondition() : "");
            cbLarvae.setSelectedItem(t.getLarvaeFound() != null ? t.getLarvaeFound() : "NOT_CONFIRMED");
            tfReqAction.setText(t.getRequiredAction() != null ? t.getRequiredAction() : "");
            tfRemarks.setText(t.getRemarks() != null ? t.getRemarks() : "");
        }
    }

    // Manager: any task. Inspector: only own task.
    private void runOnSelected(TaskAction action) {
        if (!authManager.isManager() && !authManager.isInspector()) {
            JOptionPane.showMessageDialog(this, "Manager or Inspector login required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select an inspection task first.");
            return;
        }
        String id = String.valueOf(model.getValueAt(r, 0));

        if (!authManager.isManager() && !isOwnTask(taskManager.getTaskByID(id))) {
            JOptionPane.showMessageDialog(this, "You can only work on your own tasks.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            action.run(id);
            refreshData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- DATA ----------

    private Set<String> getBusyInspectorIdentifiers() {
        Set<String> busy = new HashSet<>();
        for (InspectionTask t : taskManager.getInspectionTasks()) {
            boolean isActive = "PENDING".equalsIgnoreCase(t.getStatus())
                    || "IN_PROGRESS".equalsIgnoreCase(t.getStatus());
            if (isActive && t.getAssignedTo() != null && !t.getAssignedTo().trim().isEmpty()) {
                busy.add(t.getAssignedTo().trim().toLowerCase());
            }
        }
        return busy;
    }

    private void reloadAvailableInspectors() {
        cbInspector.removeAllItems();
        Set<String> busy = getBusyInspectorIdentifiers();
        List<Inspector> available = inspectorManager.getAvailableInspectors();
        for (Inspector insp : available) {
            boolean hasActiveTask = busy.contains(insp.getInspectorID().toLowerCase())
                    || (insp.getName() != null && busy.contains(insp.getName().toLowerCase()));
            if (!hasActiveTask) {
                cbInspector.addItem(insp.getInspectorID() + " - " + insp.getName() + " (" + insp.getAssignedWard() + ")");
            }
        }
    }

    public final void refreshData() {
        inspectorManager.loadAllInspectors();
        taskManager.loadAllTasks();
        applyRoleAccess();
        reloadAvailableInspectors();

        model.setRowCount(0);
        for (InspectionTask t : taskManager.getInspectionTasks()) {
            if (!canSee(t)) {
                continue;
            }
            model.addRow(new Object[]{
                    t.getTaskID(),
                    t.getReportID(),
                    t.getAssignedTo(),
                    t.getStatus(),
                    t.getDeadline(),
                    t.getLarvaeFound(),
                    t.getSiteCondition(),
                    t.getRequiredAction(),
                    t.getRemarks()
            });
        }
    }
}