package controller;

import database.LoginDatabase;
import database.StudentDatabase;
import view.LoginView;
import view.StudentManagementView;

import javax.swing.JOptionPane;

/**
 * Handles login button events and opens the dashboard after successful login.
 */
public class LoginController {
    private final LoginView loginView;
    private final LoginDatabase loginDatabase;

    public LoginController(LoginView loginView) {
        this.loginView = loginView;
        this.loginDatabase = new LoginDatabase();
        updateLoginHint();
        this.loginView.addLoginListener(event -> login());
    }

    private void login() {
        String username = loginView.getUsername();
        String password = loginView.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(loginView, "Please enter username and password.");
            return;
        }

        if (!loginDatabase.hasRegisteredUser()) {
            registerFirstUser(username, password);
            return;
        }

        if (!loginDatabase.isValidLogin(username, password)) {
            JOptionPane.showMessageDialog(loginView, "Invalid login. Use the first registered username and password.");
            return;
        }

        openDashboard();
    }

    private void registerFirstUser(String username, String password) {
        boolean saved = loginDatabase.saveFirstUser(username, password);
        if (!saved) {
            JOptionPane.showMessageDialog(loginView, "Could not save login details.");
            return;
        }

        JOptionPane.showMessageDialog(loginView, "First login saved. Use the same username and password next time.");
        openDashboard();
    }

    private void openDashboard() {
        StudentDatabase database = new StudentDatabase();
        StudentManagementView dashboardView = new StudentManagementView();
        new StudentController(dashboardView, database);

        dashboardView.setVisible(true);
        loginView.dispose();
    }

    private void updateLoginHint() {
        if (loginDatabase.hasRegisteredUser()) {
            loginView.setSubtitle("Login with your registered username and password");
        } else {
            loginView.setSubtitle("First login will create the only allowed account");
        }
    }
}
