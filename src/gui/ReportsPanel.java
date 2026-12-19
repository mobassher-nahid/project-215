package gui;

import Service.AuthManager;
import Service.ReportManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import model.Report;

public class ReportsPanel extends JPanel {

    private final ReportManager reportManager;
    private final AuthManager authManager;
    private final DefaultTableModel model;
    private final JTable table;

    // Manager-only panel (hidden for everyone else)
    private final JPanel supPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final JTextField tfLocation = new JTextField(10);
    private final JTextField tfArea = new JTextField(8);
    private final JTextField tfDesc = new JTextField(12);
    private final JTextField tfReporter = new JTextField(8);

    private final JTextField tfSearchArea = new JTextField(8);
    private final JComboBox<String> cbFilterStatus = new JComboBox<>(
            new String[]{"", "PENDING_REVIEW", "INSPECTION_ASSIGNED", "INSPECTION_IN_PROGRESS",
                "INSPECTION_COMPLETED", "CLEANUP_ASSIGNED", "CLEANUP_IN_PROGRESS",
                "PENDING_VERIFICATION", "COMPLETED"}
    );
    private final JComboBox<String> cbFilterPriority = new JComboBox<>(
            new String[]{"", "NOT_SET", "LOW", "MEDIUM", "HIGH"}
    );
    private final JComboBox<String> cbSetPriority = new JComboBox<>(
            new String[]{"LOW", "MEDIUM", "HIGH"}
    );

    public ReportsPanel(ReportManager reportManager, AuthManager authManager) {
        this.reportManager = reportManager;
        this.authManager = authManager;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        model = new DefaultTableModel(
                new String[]{"ID", "Location", "Area", "Description", "Priority", "Status", "Reporter"}, 0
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

        JPanel topFilter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topFilter.add(new JLabel("Area:"));
        topFilter.add(tfSearchArea);
        JButton btnSearch = new JButton("Search");
        btnSearch.addActionListener(e -> loadRows(reportManager.searchReportsByArea(tfSearchArea.getText())));

        topFilter.add(new JLabel("Status:"));
        topFilter.add(cbFilterStatus);
        topFilter.add(new JLabel("Priority:"));
        topFilter.add(cbFilterPriority);

        JButton btnFilter = new JButton("Filter");
        btnFilter.addActionListener(e -> loadRows(reportManager.filterReports(
                (String) cbFilterStatus.getSelectedItem(),
                (String) cbFilterPriority.getSelectedItem()
        )));

        JButton btnAll = new JButton("All");
        btnAll.addActionListener(e -> refreshData());

        topFilter.add(btnSearch);
        topFilter.add(btnFilter);
        topFilter.add(btnAll);

        JPanel createPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        createPanel.setBorder(BorderFactory.createTitledBorder("Submit Report (Everyone)"));
        createPanel.add(new JLabel("Location:"));
        createPanel.add(tfLocation);
        createPanel.add(new JLabel("Area:"));
        createPanel.add(tfArea);
        createPanel.add(new JLabel("Desc:"));
        createPanel.add(tfDesc);
        createPanel.add(new JLabel("By:"));
        createPanel.add(tfReporter);

        JButton btnSubmit = new JButton("Submit");
        btnSubmit.addActionListener(e -> submitReport());
        createPanel.add(btnSubmit);

        supPanel.setBorder(BorderFactory.createTitledBorder("Manager Actions"));
        supPanel.add(new JLabel("Priority:"));
        supPanel.add(cbSetPriority);

        JButton btnSetPrio = new JButton("Set Priority");
        JButton btnUpdate = new JButton("Update Selected");
        JButton btnDelete = new JButton("Delete Selected");

        btnSetPrio.addActionListener(e -> runSupervisor(() -> {
            String id = selectedId();
            if (id != null && reportManager.updatePriority(id, (String) cbSetPriority.getSelectedItem())) {
                refreshData();
            }
        }));

        btnUpdate.addActionListener(e -> runSupervisor(() -> {
            String id = selectedId();
            if (id != null && reportManager.updateReport(id, tfLocation.getText(), tfArea.getText(), tfDesc.getText())) {
                refreshData();
            }
        }));

        btnDelete.addActionListener(e -> runSupervisor(() -> {
            String id = selectedId();
            if (id != null && reportManager.deleteReport(id)) {
                clearCreateFields();
                refreshData();
            }
        }));

        supPanel.add(btnSetPrio);
        supPanel.add(btnUpdate);
        supPanel.add(btnDelete);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.add(createPanel);
        bottom.add(supPanel);

        add(topFilter, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        refreshData();
    }

    private void populateFieldsFromSelectedRow() {
        int r = table.getSelectedRow();
        if (r < 0) {
            return;
        }
        tfLocation.setText(String.valueOf(model.getValueAt(r, 1)));
        tfArea.setText(String.valueOf(model.getValueAt(r, 2)));
        tfDesc.setText(String.valueOf(model.getValueAt(r, 3)));
    }

    private void clearCreateFields() {
        tfLocation.setText("");
        tfArea.setText("");
        tfDesc.setText("");
        tfReporter.setText("");
    }

    private void submitReport() {
        try {
            String locText = tfLocation.getText().trim();
            String areaText = tfArea.getText().trim();
            int matchedCount = 0;

            if (!areaText.isEmpty() || !locText.isEmpty()) {
                List<Report> allReports = reportManager.getAllReports();
                for (Report r : allReports) {
                    boolean sameArea = !areaText.isEmpty() && r.getArea().equalsIgnoreCase(areaText);
                    boolean sameLoc = !locText.isEmpty() && r.getLocation().equalsIgnoreCase(locText);
                    if (sameArea || sameLoc) {
                        matchedCount++;
                    }
                }
            }

            if (matchedCount > 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Warning: Repeated location/area detected (" + matchedCount + " existing report(s)).",
                        "Repeated Location Warning",
                        JOptionPane.WARNING_MESSAGE
                );
            }
            reportManager.createReport(
                    tfLocation.getText(),
                    tfArea.getText(),
                    tfDesc.getText(),
                    tfReporter.getText()
            );
            clearCreateFields();
            refreshData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Only Manager can run these actions
    private void runSupervisor(Runnable action) {
        if (!authManager.isManager()) {
            JOptionPane.showMessageDialog(this, "Manager login required.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            action.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String selectedId() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a report first.");
            return null;
        }
        return String.valueOf(model.getValueAt(r, 0));
    }

    private void loadRows(List<Report> list) {
        model.setRowCount(0);
        for (Report r : list) {
            model.addRow(new Object[]{
                    r.getReportID(), r.getLocation(), r.getArea(), r.getDescription(),
                    r.getPriority(), r.getStatus(), r.getReportedBy()
            });
        }
    }

    public final void refreshData() {
        supPanel.setVisible(authManager.isManager());
        loadRows(reportManager.getAllReports());
        revalidate();
        repaint();
    }
}