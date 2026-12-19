package gui;

import Service.AuthManager;
import Service.InspectorManager;
import Service.TeamManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.CleaningTeam;
import model.Inspector;

public class TeamPanel extends JPanel {

    private final InspectorManager inspectorManager;
    private final TeamManager teamManager;
    private final AuthManager authManager;

    private final DefaultTableModel inspModel;
    private final JTable inspTable;
    private final DefaultTableModel teamModel;
    private final JTable teamTable;

    private final JTextField tfName = new JTextField(9);
    private final JTextField tfPhone = new JTextField(9);
    private final JTextField tfWard = new JTextField(7);
    private final JTextField tfUsername = new JTextField(8);
    private final JPasswordField pfPassword = new JPasswordField(8);

    public TeamPanel(InspectorManager inspectorManager, TeamManager teamManager, AuthManager authManager) {
        this.inspectorManager = inspectorManager;
        this.teamManager = teamManager;
        this.authManager = authManager;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Username is the LAST column, so the other column numbers stay the same
        inspModel = new DefaultTableModel(
                new String[]{"ID", "Name", "Phone", "Ward", "Available", "Username"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        inspTable = new JTable(inspModel);

        teamModel = new DefaultTableModel(
                new String[]{"ID", "Team Name", "Contact", "Ward", "Available", "Username"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        teamTable = new JTable(teamModel);

        inspTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFromInspectorRow();
            }
        });

        teamTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFromTeamRow();
            }
        });

        JPanel tablesSplit = new JPanel(new GridLayout(1, 2, 8, 8));
        JScrollPane spInsp = new JScrollPane(inspTable);
        spInsp.setBorder(BorderFactory.createTitledBorder("Inspectors"));
        JScrollPane spTeam = new JScrollPane(teamTable);
        spTeam.setBorder(BorderFactory.createTitledBorder("Cleaning Teams"));
        tablesSplit.add(spInsp);
        tablesSplit.add(spTeam);

        JPanel formRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formRow.setBorder(BorderFactory.createTitledBorder("Team / Inspector Details (Manager)"));
        formRow.add(new JLabel("Name:"));
        formRow.add(tfName);
        formRow.add(new JLabel("Phone/Contact:"));
        formRow.add(tfPhone);
        formRow.add(new JLabel("Ward:"));
        formRow.add(tfWard);
        formRow.add(new JLabel("Username:"));
        formRow.add(tfUsername);
        formRow.add(new JLabel("Password:"));
        formRow.add(pfPassword);

        JButton btnAddInsp = new JButton("Add Inspector");
        JButton btnUpdInsp = new JButton("Update Inspector");
        JButton btnAvailInsp = new JButton("Toggle Insp Avail");
        JButton btnDelInsp = new JButton("Delete Inspector");

        JButton btnAddTeam = new JButton("Add Team");
        JButton btnUpdTeam = new JButton("Update Team");
        JButton btnAvailTeam = new JButton("Toggle Team Avail");
        JButton btnDelTeam = new JButton("Delete Team");

        JButton btnRefresh = new JButton("Refresh");

        btnAddInsp.addActionListener(e -> runSup(() -> {
            inspectorManager.addInspector(
                    tfName.getText().trim(),
                    tfPhone.getText().trim(),
                    tfWard.getText().trim(),
                    tfUsername.getText().trim(),
                    new String(pfPassword.getPassword()).trim()
            );
            clearFields();
            refreshData();
        }));

        btnUpdInsp.addActionListener(e -> runSup(() -> {
            int r = inspTable.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Select an inspector first.");
                return;
            }
            String id = String.valueOf(inspModel.getValueAt(r, 0));
            boolean currentAvail = Boolean.parseBoolean(String.valueOf(inspModel.getValueAt(r, 4)));
            if (inspectorManager.updateInspector(id, tfName.getText().trim(),
                    tfPhone.getText().trim(), tfWard.getText().trim(), currentAvail)) {
                refreshData();
            }
        }));

        btnAvailInsp.addActionListener(e -> runSup(() -> {
            int r = inspTable.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Select an inspector first.");
                return;
            }
            String id = String.valueOf(inspModel.getValueAt(r, 0));
            boolean currentAvail = Boolean.parseBoolean(String.valueOf(inspModel.getValueAt(r, 4)));
            inspectorManager.setAvailability(id, !currentAvail);
            refreshData();
        }));

        btnDelInsp.addActionListener(e -> runSup(() -> {
            int r = inspTable.getSelectedRow();
            if (r >= 0) {
                inspectorManager.deleteInspector(String.valueOf(inspModel.getValueAt(r, 0)));
                clearFields();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Select an inspector first.");
            }
        }));

        btnAddTeam.addActionListener(e -> runSup(() -> {
            boolean saved = teamManager.addTeam(
                    tfName.getText().trim(),
                    tfPhone.getText().trim(),
                    tfWard.getText().trim(),
                    tfUsername.getText().trim(),
                    new String(pfPassword.getPassword()).trim()
            );
            if (!saved) {
                JOptionPane.showMessageDialog(this, "Could not save the team.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            clearFields();
            refreshData();
        }));

        btnUpdTeam.addActionListener(e -> runSup(() -> {
            int r = teamTable.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Select a cleaning team first.");
                return;
            }
            String id = String.valueOf(teamModel.getValueAt(r, 0));
            if (teamManager.updateTeam(id, tfName.getText().trim(),
                    tfPhone.getText().trim(), tfWard.getText().trim())) {
                refreshData();
            }
        }));

        btnAvailTeam.addActionListener(e -> runSup(() -> {
            int r = teamTable.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Select a cleaning team first.");
                return;
            }
            String id = String.valueOf(teamModel.getValueAt(r, 0));
            boolean currentAvail = Boolean.parseBoolean(String.valueOf(teamModel.getValueAt(r, 4)));
            teamManager.setAvailability(id, !currentAvail);
            refreshData();
        }));

        btnDelTeam.addActionListener(e -> runSup(() -> {
            int r = teamTable.getSelectedRow();
            if (r >= 0) {
                teamManager.deleteTeam(String.valueOf(teamModel.getValueAt(r, 0)));
                clearFields();
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Select a cleaning team first.");
            }
        }));

        btnRefresh.addActionListener(e -> refreshData());

        JPanel inspBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inspBtnRow.setBorder(BorderFactory.createTitledBorder("Inspector Actions"));
        inspBtnRow.add(btnAddInsp);
        inspBtnRow.add(btnUpdInsp);
        inspBtnRow.add(btnAvailInsp);
        inspBtnRow.add(btnDelInsp);

        JPanel teamBtnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        teamBtnRow.setBorder(BorderFactory.createTitledBorder("Cleaning Team & View Actions"));
        teamBtnRow.add(btnAddTeam);
        teamBtnRow.add(btnUpdTeam);
        teamBtnRow.add(btnAvailTeam);
        teamBtnRow.add(btnDelTeam);
        teamBtnRow.add(btnRefresh);

        JPanel actionsStack = new JPanel(new GridLayout(2, 1, 4, 4));
        actionsStack.add(inspBtnRow);
        actionsStack.add(teamBtnRow);

        JPanel bottom = new JPanel(new BorderLayout(4, 4));
        bottom.add(formRow, BorderLayout.NORTH);
        bottom.add(actionsStack, BorderLayout.CENTER);

        add(tablesSplit, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshData();
    }

    @FunctionalInterface
    private interface SupAction {
        void run() throws Exception;
    }

    private void populateFromInspectorRow() {
        int r = inspTable.getSelectedRow();
        if (r < 0) {
            return;
        }
        tfName.setText(String.valueOf(inspModel.getValueAt(r, 1)));
        tfPhone.setText(String.valueOf(inspModel.getValueAt(r, 2)));
        tfWard.setText(String.valueOf(inspModel.getValueAt(r, 3)));
    }

    private void populateFromTeamRow() {
        int r = teamTable.getSelectedRow();
        if (r < 0) {
            return;
        }
        tfName.setText(String.valueOf(teamModel.getValueAt(r, 1)));
        tfPhone.setText(String.valueOf(teamModel.getValueAt(r, 2)));
        tfWard.setText(String.valueOf(teamModel.getValueAt(r, 3)));
    }

    private void clearFields() {
        tfName.setText("");
        tfPhone.setText("");
        tfWard.setText("");
        tfUsername.setText("");
        pfPassword.setText("");
    }

    private void runSup(SupAction action) {
        if (!authManager.isManager()) {
            JOptionPane.showMessageDialog(this, "Manager login required.",
                    "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            action.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public final void refreshData() {
        inspectorManager.loadAllInspectors();

        inspModel.setRowCount(0);
        for (Inspector i : inspectorManager.getAllInspectors()) {
            inspModel.addRow(new Object[]{
                    i.getInspectorID(), i.getName(), i.getPhone(),
                    i.getAssignedWard(), i.isAvailable(), i.getUsername()
            });
        }

        teamModel.setRowCount(0);
        for (CleaningTeam t : teamManager.getAllTeams()) {
            teamModel.addRow(new Object[]{
                    t.getTeamID(), t.getTeamName(), t.getContactNumber(),
                    t.getAssignedWard(), t.isAvailable(), t.getUsername()
            });
        }
    }
}