package gui;

import Service.AuthManager;
import Service.TaskManager;
import Service.TeamManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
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
import model.CleaningTeam;
import model.CleanupTask;
import model.Task;

public class CleanupPanel extends JPanel {

    private final TaskManager taskManager;
    private final TeamManager teamManager;
    private final AuthManager authManager;
    private final DefaultTableModel model;
    private final JTable table;

    private final JPanel assignRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JLabel lblReinsp = new JLabel("Reinsp Date:");
    private final JButton btnVerifyYes = new JButton("Verify Pass");
    private final JButton btnVerifyFail = new JButton("Verify Fail");
    private final JButton btnReinspect = new JButton("Reinspect");

    private final JTextField tfReportId = new JTextField(7);
    private final JComboBox<String> cbTeam = new JComboBox<>();
    private final JTextField tfDeadline = new JTextField(LocalDate.now().plusDays(3).toString(), 9);

    private final JTextField tfActionTaken = new JTextField(10);
    private final JTextField tfRemarks = new JTextField(10);
    private final JTextField tfReinspDeadline = new JTextField(LocalDate.now().plusDays(2).toString(), 9);

    public CleanupPanel(TaskManager taskManager, TeamManager teamManager, AuthManager authManager) {
        this.taskManager = taskManager;
        this.teamManager = teamManager;
        this.authManager = authManager;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        model = new DefaultTableModel(
                new String[]{
                    "Task ID", "Report ID", "Team", "Status",
                    "Deadline", "Verified", "Action Taken", "Remarks"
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

        assignRow.setBorder(BorderFactory.createTitledBorder("Assign Cleanup (Manager)"));
        assignRow.add(new JLabel("Report ID:"));
        assignRow.add(tfReportId);
        assignRow.add(new JLabel("Available Team:"));
        assignRow.add(cbTeam);
        assignRow.add(new JLabel("Deadline (YYYY-MM-DD):"));
        assignRow.add(tfDeadline);

        JButton btnAssign = new JButton("Assign");
        btnAssign.addActionListener(e -> assignCleanup());
        assignRow.add(btnAssign);

        JPanel fieldsRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fieldsRow.setBorder(BorderFactory.createTitledBorder("Cleanup Result"));
        fieldsRow.add(new JLabel("Action:"));
        fieldsRow.add(tfActionTaken);
        fieldsRow.add(new JLabel("Remarks:"));
        fieldsRow.add(tfRemarks);
        fieldsRow.add(lblReinsp);
        fieldsRow.add(tfReinspDeadline);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonsRow.setBorder(BorderFactory.createTitledBorder("Cleanup & Verification Actions"));

        JButton btnStart = new JButton("Start");
        JButton btnSubmit = new JButton("Submit Result");
        JButton btnComplete = new JButton("Complete");
        JButton btnRefresh = new JButton("Refresh");

        // Team + Manager
        btnStart.addActionListener(e -> runOnSelected(false, id -> taskManager.startTask(id)));
        btnSubmit.addActionListener(e -> runOnSelected(false, id -> taskManager.submitCleanupResult(
                id, tfActionTaken.getText().trim(), tfRemarks.getText().trim()
        )));
        btnComplete.addActionListener(e -> runOnSelected(false, id -> taskManager.completeTask(id)));

        // Manager only
        btnVerifyYes.addActionListener(e -> runOnSelected(true, id -> taskManager.verifyCleanup(id, true)));
        btnVerifyFail.addActionListener(e -> runOnSelected(true, id -> taskManager.verifyCleanup(id, false)));
        btnReinspect.addActionListener(e -> runOnSelected(true, id -> taskManager.createReinspectionTask(
                id, LocalDate.parse(tfReinspDeadline.getText().trim())
        )));
        btnRefresh.addActionListener(e -> refreshData());

        buttonsRow.add(btnStart);
        buttonsRow.add(btnSubmit);
        buttonsRow.add(btnComplete);
        buttonsRow.add(btnVerifyYes);
        buttonsRow.add(btnVerifyFail);
        buttonsRow.add(btnReinspect);
        buttonsRow.add(btnRefresh);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(assignRow);
        bottom.add(fieldsRow);
        bottom.add(buttonsRow);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshData();
    }

    @FunctionalInterface
    private interface TaskAction {
        void run(String id) throws Exception;
    }

    // ---------- ROLE HELPERS ----------

    private boolean isOwnTask(Task t) {
        String me = authManager.getCurrentUserID();
        return me != null && t != null && me.equalsIgnoreCase(t.getAssignedTo());
    }

    // Manager sees all, Cleanup Team sees only own, others see nothing
    private boolean canSee(Task t) {
        if (authManager.isManager()) {
            return true;
        }
        return authManager.isCleanupTeam() && isOwnTask(t);
    }

    private void applyRoleAccess() {
        boolean mgr = authManager.isManager();
        assignRow.setVisible(mgr);
        lblReinsp.setVisible(mgr);
        tfReinspDeadline.setVisible(mgr);
        btnVerifyYes.setVisible(mgr);
        btnVerifyFail.setVisible(mgr);
        btnReinspect.setVisible(mgr);
        revalidate();
        repaint();
    }

    // ---------- ACTIONS ----------

    private void assignCleanup() {
        if (!authManager.isManager()) {
            JOptionPane.showMessageDialog(this, "Manager login required.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String selectedItem = (String) cbTeam.getSelectedItem();
            if (selectedItem == null || selectedItem.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "No available team selected.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String teamId = selectedItem.split(" - ")[0].trim();

            taskManager.addCleanupTask(
                    tfReportId.getText().trim(),
                    teamId,
                    "PENDING",
                    LocalDate.parse(tfDeadline.getText().trim()),
                    "",
                    "",
                    false
            );
            tfReportId.setText("");
            refreshData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateFieldsFromSelectedRow() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        String taskId = String.valueOf(model.getValueAt(r, 0));
        if (taskManager.getTaskByID(taskId) instanceof CleanupTask t) {
            tfActionTaken.setText(t.getActionTaken() != null ? t.getActionTaken() : "");
            tfRemarks.setText(t.getRemarks() != null ? t.getRemarks() : "");
        }
    }

    // managerOnly = true  -> only Manager (verify, reinspect)
    // managerOnly = false -> Manager, or Cleanup Team on its own task
    private void runOnSelected(boolean managerOnly, TaskAction action) {
        boolean allowedRole = authManager.isManager()
                || (!managerOnly && authManager.isCleanupTeam());
        if (!allowedRole) {
            JOptionPane.showMessageDialog(this,
                    managerOnly ? "Manager login required." : "Manager or Cleanup Team login required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a cleanup task first.");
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

    private void reloadAvailableTeams() {
        cbTeam.removeAllItems();
        List<CleaningTeam> available = teamManager.getAvailableTeams();
        for (CleaningTeam team : available) {
            cbTeam.addItem(team.getTeamID() + " - " + team.getTeamName() + " (" + team.getAssignedWard() + ")");
        }
    }

    public final void refreshData() {
        applyRoleAccess();
        reloadAvailableTeams();

        model.setRowCount(0);
        for (CleanupTask t : taskManager.getCleanupTasks()) {
            if (!canSee(t)) {
                continue;
            }
            model.addRow(new Object[]{
                    t.getTaskID(),
                    t.getReportID(),
                    t.getAssignedTo(),
                    t.getStatus(),
                    t.getDeadline(),
                    t.isVerified(),
                    t.getActionTaken(),
                    t.getRemarks()
            });
        }
    }
}