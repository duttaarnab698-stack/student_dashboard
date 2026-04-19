package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Login screen shown before the student dashboard.
 */
public class LoginView extends JFrame {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JButton loginButton = new JButton("Login");
    private final JLabel subtitleLabel = new JLabel("First login will create the only allowed account");

    public LoginView() {
        setTitle("Student Management Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 360);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(420, 330));

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(Theme.BACKGROUND);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));

        JLabel titleLabel = new JLabel("Student Management System");
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        subtitleLabel.setForeground(Theme.MUTED_TEXT);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JPanel headerPanel = new JPanel(new GridBagLayout());
        headerPanel.setOpaque(false);
        GridBagConstraints headerConstraints = new GridBagConstraints();
        headerConstraints.gridx = 0;
        headerConstraints.gridy = 0;
        headerConstraints.anchor = GridBagConstraints.WEST;
        headerPanel.add(titleLabel, headerConstraints);
        headerConstraints.gridy = 1;
        headerConstraints.insets = new Insets(6, 0, 0, 0);
        headerPanel.add(subtitleLabel, headerConstraints);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(28, 0, 0, 0));

        styleField(usernameField);
        styleField(passwordField);
        styleButton(loginButton, Theme.ACCENT);

        addFormRow(formPanel, "Username", usernameField, 0);
        addFormRow(formPanel, "Password", passwordField, 1);

        GridBagConstraints buttonConstraints = new GridBagConstraints();
        buttonConstraints.gridx = 1;
        buttonConstraints.gridy = 2;
        buttonConstraints.fill = GridBagConstraints.HORIZONTAL;
        buttonConstraints.insets = new Insets(18, 0, 0, 0);
        formPanel.add(loginButton, buttonConstraints);

        rootPanel.add(headerPanel, BorderLayout.NORTH);
        rootPanel.add(formPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    private void addFormRow(JPanel panel, String labelText, JTextField field, int row) {
        JLabel label = new JLabel(labelText);
        label.setForeground(Theme.TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(0, 0, 14, 16);
        panel.add(label, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(0, 0, 14, 0);
        panel.add(field, fieldConstraints);
    }

    private void styleField(JTextField field) {
        field.setBackground(Theme.FIELD_BACKGROUND);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(9, 10, 9, 10)
        ));
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(brighten(color, 0.18f)),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent event) {
                button.setBackground(brighten(color, 0.12f));
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setBackground(color);
            }
        });
    }

    private Color brighten(Color color, float amount) {
        int red = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * amount));
        int green = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * amount));
        int blue = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * amount));
        return new Color(red, green, blue);
    }

    public String getUsername() {
        return usernameField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    public void setSubtitle(String subtitle) {
        subtitleLabel.setText(subtitle);
    }

    public void addLoginListener(ActionListener listener) {
        loginButton.addActionListener(listener);
        passwordField.addActionListener(listener);
    }
}
