package gui;

import Service.AuthManager;
import Service.InspectorManager;
import Service.TeamManager;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginPanel extends JPanel {

    private static final String ROLE_MANAGER = "Manager";
    private static final String ROLE_INSPECTOR = "Inspector";
    private static final String ROLE_TEAM = "Cleanup Team";

    private final JLabel lblStatus = new JLabel("Status: Logged Out (General User Mode)");
    private final JComboBox<String> cbRole = new JComboBox<>(
            new String[]{ROLE_MANAGER, ROLE_INSPECTOR, ROLE_TEAM}
    );

    public LoginPanel(AuthManager authManager,
            InspectorManager inspectorManager,
            TeamManager teamManager,
            Runnable onLoginSuccess,
            Runnable onLogout) {

        setLayout(new FlowLayout(FlowLayout.LEFT, 8, 12));
        setBorder(BorderFactory.createTitledBorder("Login"));

        JTextField tfUser = new JTextField(10);
        JPasswordField pfPass = new JPasswordField(10);

        JButton btnLogin = new JButton("Login");
        JButton btnLogout = new JButton("Logout");

        btnLogin.addActionListener(e -> {
            String u = tfUser.getText();
            String p = new String(pfPass.getPassword());
            String role = (String) cbRole.getSelectedItem();

            boolean wasLoggedIn = authManager.isAuthenticated();
            boolean ok;

            if (ROLE_MANAGER.equals(role)) {
                ok = authManager.loginManager(u, p);
            } else if (ROLE_INSPECTOR.equals(role)) {
                ok = authManager.loginInspector(u, p, inspectorManager);
            } else {
                ok = authManager.loginCleanupTeam(u, p, teamManager);
            }

            pfPass.setText("");
            syncStatus(authManager);

            if (ok) {
                if (onLoginSuccess != null) {
                    onLoginSuccess.run();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                // login() starts with logout(), so a failed try ends the old session
                if (wasLoggedIn && onLogout != null) {
                    onLogout.run();
                }
            }
        });

        btnLogout.addActionListener(e -> {
            authManager.logout();
            syncStatus(authManager);
            if (onLogout != null) {
                onLogout.run();
            }
        });

        add(new JLabel("Role:"));
        add(cbRole);
        add(new JLabel("Username:"));
        add(tfUser);
        add(new JLabel("Password:"));
        add(pfPass);
        add(btnLogin);
        add(btnLogout);
        add(lblStatus);

        syncStatus(authManager);
    }

    public final void syncStatus(AuthManager authManager) {
        if (authManager.isAuthenticated()) {
            String role = authManager.isManager() ? ROLE_MANAGER
                    : authManager.isInspector() ? ROLE_INSPECTOR : ROLE_TEAM;
            lblStatus.setText("Status: Logged in as "
                    + authManager.getCurrentUsername() + " (" + role + ")");
        } else {
            lblStatus.setText("Status: Logged Out (General User Mode)");
        }
    }
}