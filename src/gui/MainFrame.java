package gui;

import Service.AuthManager;
import Service.HistoryManager;
import Service.InspectorManager;
import Service.ReportManager;
import Service.TaskManager;
import Service.TeamManager;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final AuthManager authManager;
    private final ReportManager reportManager;
    private final LoginPanel loginPanel;
    private final DashboardPanel dashboardPanel;
    private final ReportsPanel reportsPanel;
    private final InspectionPanel inspectionPanel;
    private final CleanupPanel cleanupPanel;
    private final TeamPanel teamPanel;
    private final HistoryPanel historyPanel;

    private final JLabel lblRoleBadge = new JLabel("Role: General User", JLabel.CENTER);

    private final JButton btnLogin = new JButton("Login");
    private final JButton btnDashboard = new JButton("Dashboard");
    private final JButton btnReports = new JButton("Reports");
    private final JButton btnInspection = new JButton("Inspection");
    private final JButton btnCleanup = new JButton("Cleanup");
    private final JButton btnTeam = new JButton("Team");
    private final JButton btnHistory = new JButton("History");

    public MainFrame() {
        this.authManager = new AuthManager();
        this.reportManager = new ReportManager();
        InspectorManager inspectorManager = new InspectorManager();
        TeamManager teamManager = new TeamManager();
        TaskManager taskManager = new TaskManager(reportManager, inspectorManager, teamManager);
        HistoryManager historyManager = new HistoryManager();

        setTitle("DBRMS - Dengue Breeding Site & Response Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        dashboardPanel = new DashboardPanel(reportManager, taskManager);
        reportsPanel = new ReportsPanel(reportManager, authManager);
        inspectionPanel = new InspectionPanel(taskManager, inspectorManager, authManager, reportManager);
        cleanupPanel = new CleanupPanel(taskManager, teamManager, authManager);
        teamPanel = new TeamPanel(inspectorManager, teamManager, authManager);
        historyPanel = new HistoryPanel(historyManager);

        loginPanel = new LoginPanel(
                authManager,
                inspectorManager,
                teamManager,
                () -> {
                    syncNavigationAccess();
                    refreshAllPanels();
                    showScreen(defaultScreenForRole());
                },
                () -> {
                    syncNavigationAccess();
                    refreshAllPanels();
                    showScreen("REPORTS");
                }
        );

        contentPanel.add(loginPanel, "LOGIN");
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(reportsPanel, "REPORTS");
        contentPanel.add(inspectionPanel, "INSPECTION");
        contentPanel.add(cleanupPanel, "CLEANUP");
        contentPanel.add(teamPanel, "TEAM");
        contentPanel.add(historyPanel, "HISTORY");

        add(buildSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        syncNavigationAccess();
        showScreen("REPORTS");
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new GridLayout(0, 1, 6, 6));
        side.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        lblRoleBadge.setBorder(BorderFactory.createEtchedBorder());
        side.add(lblRoleBadge);

        btnReports.addActionListener(e -> showScreen("REPORTS"));
        btnLogin.addActionListener(e -> showScreen("LOGIN"));
        btnDashboard.addActionListener(e -> showScreen("DASHBOARD"));
        btnInspection.addActionListener(e -> showScreen("INSPECTION"));
        btnCleanup.addActionListener(e -> showScreen("CLEANUP"));
        btnTeam.addActionListener(e -> showScreen("TEAM"));
        btnHistory.addActionListener(e -> showScreen("HISTORY"));

        side.add(btnReports);
        side.add(btnLogin);
        side.add(btnDashboard);
        side.add(btnInspection);
        side.add(btnCleanup);
        side.add(btnTeam);
        side.add(btnHistory);
        return side;
    }

    // Which role can open which screen
    private boolean canAccess(String name) {
        return switch (name) {
            case "DASHBOARD", "TEAM", "HISTORY" -> authManager.isManager();
            case "INSPECTION" -> authManager.isManager() || authManager.isInspector();
            case "CLEANUP" -> authManager.isManager() || authManager.isCleanupTeam();
            default -> true; // LOGIN, REPORTS
        };
    }

    private String defaultScreenForRole() {
        if (authManager.isManager()) {
            return "DASHBOARD";
        }
        if (authManager.isInspector()) {
            return "INSPECTION";
        }
        if (authManager.isCleanupTeam()) {
            return "CLEANUP";
        }
        return "REPORTS";
    }

    private String roleText() {
        if (authManager.isManager()) {
            return "Manager";
        }
        if (authManager.isInspector()) {
            return "Inspector";
        }
        if (authManager.isCleanupTeam()) {
            return "Cleanup Team";
        }
        return "General User";
    }

    private void syncNavigationAccess() {
        lblRoleBadge.setText("Role: " + roleText());

        btnDashboard.setVisible(canAccess("DASHBOARD"));
        btnInspection.setVisible(canAccess("INSPECTION"));
        btnCleanup.setVisible(canAccess("CLEANUP"));
        btnTeam.setVisible(canAccess("TEAM"));
        btnHistory.setVisible(canAccess("HISTORY"));
    }

    private void refreshAllPanels() {
        loginPanel.syncStatus(authManager);
        reportsPanel.refreshData();
        if (canAccess("DASHBOARD")) {
            dashboardPanel.refreshData();
        }
        if (canAccess("INSPECTION")) {
            inspectionPanel.refreshData();
        }
        if (canAccess("CLEANUP")) {
            cleanupPanel.refreshData();
        }
        if (canAccess("TEAM")) {
            teamPanel.refreshData();
        }
        if (canAccess("HISTORY")) {
            historyPanel.refreshData();
        }
    }

    private void showScreen(String name) {
        syncNavigationAccess();
        if (!canAccess(name)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Your role (" + roleText() + ") cannot open this section.",
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );
            cardLayout.show(contentPanel, "REPORTS");
            reportsPanel.refreshData();
            return;
        }
        refreshAllPanels();
        cardLayout.show(contentPanel, name);
    }
}