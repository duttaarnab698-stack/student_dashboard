package view;

import model.Student;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

/**
 * Main dashboard window. It contains the form, action buttons and JTable.
 */
public class StudentManagementView extends JFrame {
    private final JTextField idField = new JTextField(16);
    private final JTextField nameField = new JTextField(16);
    private final JTextField departmentField = new JTextField(16);
    private final JTextField emailField = new JTextField(16);

    private final JButton addButton = new JButton("Add");
    private final JButton updateButton = new JButton("Update");
    private final JButton deleteButton = new JButton("Delete");
    private final JButton searchButton = new JButton("Search ID");
    private final JButton resetButton = new JButton("Reset");
    private final JButton exportButton = new JButton("Export CSV");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Department", "Email"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable studentTable = new JTable(tableModel);
    private final TableRowSorter<DefaultTableModel> tableSorter = new TableRowSorter<>(tableModel);
    private final JLabel statusLabel = new JLabel("Ready");

    public StudentManagementView() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 18));
        rootPanel.setBackground(Theme.BACKGROUND);
        rootPanel.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        rootPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        rootPanel.add(createTablePanel(), BorderLayout.CENTER);
        rootPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        setContentPane(rootPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel wrapperPanel = new JPanel(new BorderLayout(18, 0));
        wrapperPanel.setOpaque(false);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.SURFACE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        addFormField(formPanel, "Student ID", idField, 0, 0);
        addFormField(formPanel, "Name", nameField, 0, 1);
        addFormField(formPanel, "Department", departmentField, 1, 0);
        addFormField(formPanel, "Email", emailField, 1, 1);

        JPanel titlePanel = new JPanel(new BorderLayout(0, 6));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Student Dashboard");
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitleLabel = new JLabel("Add, update, search, sort and export student records");
        subtitleLabel.setForeground(Theme.MUTED_TEXT);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        titlePanel.add(titleLabel, BorderLayout.NORTH);
        titlePanel.add(subtitleLabel, BorderLayout.CENTER);

        wrapperPanel.add(titlePanel, BorderLayout.NORTH);
        wrapperPanel.add(formPanel, BorderLayout.CENTER);
        return wrapperPanel;
    }

    private void addFormField(JPanel panel, String labelText, JTextField field, int row, int column) {
        styleField(field);

        JLabel label = new JLabel(labelText);
        label.setForeground(Theme.TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = column * 2;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(4, 6, 4, 10);
        panel.add(label, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = column * 2 + 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(4, 0, 4, 22);
        panel.add(field, fieldConstraints);
    }

    private JPanel createTablePanel() {
        studentTable.setRowSorter(tableSorter);
        studentTable.setBackground(Theme.SURFACE);
        studentTable.setForeground(Theme.TEXT);
        studentTable.setSelectionBackground(Theme.ACCENT);
        studentTable.setSelectionForeground(Color.WHITE);
        studentTable.setGridColor(Theme.BORDER);
        studentTable.setRowHeight(32);
        studentTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentTable.setFillsViewportHeight(true);
        studentTable.setShowVerticalLines(false);

        JTableHeader header = studentTable.getTableHeader();
        header.setBackground(Theme.FIELD_BACKGROUND);
        header.setForeground(Theme.TEXT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setReorderingAllowed(false);

        studentTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.getViewport().setBackground(Theme.SURFACE);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setOpaque(false);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setOpaque(false);

        styleButton(addButton, Theme.SUCCESS);
        styleButton(updateButton, Theme.ACCENT);
        styleButton(deleteButton, Theme.DANGER);
        styleButton(searchButton, Theme.WARNING);
        styleButton(resetButton, Theme.SECONDARY);
        styleButton(exportButton, Theme.EXPORT);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(exportButton);

        statusLabel.setForeground(Theme.MUTED_TEXT);
        statusLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        footerPanel.add(buttonPanel, BorderLayout.WEST);
        footerPanel.add(statusLabel, BorderLayout.EAST);
        return footerPanel;
    }

    private void styleField(JTextField field) {
        field.setBackground(Theme.FIELD_BACKGROUND);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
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
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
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

    public Student getFormStudent() {
        return new Student(
                idField.getText().trim(),
                nameField.getText().trim(),
                departmentField.getText().trim(),
                emailField.getText().trim()
        );
    }

    public String getStudentId() {
        return idField.getText().trim();
    }

    public void setFormStudent(Student student) {
        idField.setText(student.getId());
        nameField.setText(student.getName());
        departmentField.setText(student.getDepartment());
        emailField.setText(student.getEmail());
    }

    public void clearForm() {
        idField.setText("");
        nameField.setText("");
        departmentField.setText("");
        emailField.setText("");
        studentTable.clearSelection();
        tableSorter.setRowFilter(null);
        idField.requestFocus();
    }

    public void displayStudents(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student student : students) {
            tableModel.addRow(new Object[]{
                    student.getId(),
                    student.getName(),
                    student.getDepartment(),
                    student.getEmail()
            });
        }
    }

    public void filterByStudentId(String studentId) {
        tableSorter.setRowFilter(RowFilter.regexFilter("(?i)^" + java.util.regex.Pattern.quote(studentId) + "$", 0));
    }

    public void clearFilter() {
        tableSorter.setRowFilter(null);
    }

    private void fillFormFromSelectedRow() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        idField.setText(tableModel.getValueAt(modelRow, 0).toString());
        nameField.setText(tableModel.getValueAt(modelRow, 1).toString());
        departmentField.setText(tableModel.getValueAt(modelRow, 2).toString());
        emailField.setText(tableModel.getValueAt(modelRow, 3).toString());
    }

    public int getStudentCount() {
        return tableModel.getRowCount();
    }

    public String getTableValueAt(int row, int column) {
        return tableModel.getValueAt(row, column).toString();
    }

    public File chooseCsvFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Students to CSV");
        fileChooser.setSelectedFile(new File("students.csv"));

        int option = fileChooser.showSaveDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile();
        }

        return null;
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    public void addAddListener(ActionListener listener) {
        addButton.addActionListener(listener);
    }

    public void addUpdateListener(ActionListener listener) {
        updateButton.addActionListener(listener);
    }

    public void addDeleteListener(ActionListener listener) {
        deleteButton.addActionListener(listener);
    }

    public void addSearchListener(ActionListener listener) {
        searchButton.addActionListener(listener);
    }

    public void addResetListener(ActionListener listener) {
        resetButton.addActionListener(listener);
    }

    public void addExportListener(ActionListener listener) {
        exportButton.addActionListener(listener);
    }
}
