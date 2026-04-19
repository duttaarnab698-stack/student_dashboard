package controller;

import database.StudentDatabase;
import model.Student;
import view.StudentManagementView;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Controller class that connects the dashboard view with the data layer.
 */
public class StudentController {
    private final StudentManagementView view;
    private final StudentDatabase database;

    public StudentController(StudentManagementView view, StudentDatabase database) {
        this.view = view;
        this.database = database;

        registerListeners();
        refreshTable();
        updateStorageStatus();
    }

    private void registerListeners() {
        view.addAddListener(event -> addStudent());
        view.addUpdateListener(event -> updateStudent());
        view.addDeleteListener(event -> deleteStudent());
        view.addSearchListener(event -> searchStudent());
        view.addResetListener(event -> resetForm());
        view.addExportListener(event -> exportToCsv());
    }

    private void addStudent() {
        Student student = view.getFormStudent();
        if (!isValidStudent(student)) {
            return;
        }

        boolean added = database.addStudent(student);
        if (!added) {
            view.showError("Student ID already exists.");
            return;
        }

        refreshTable();
        updateStorageStatus();
        view.clearForm();
        view.showMessage("Student added successfully.");
    }

    private void updateStudent() {
        Student student = view.getFormStudent();
        if (!isValidStudent(student)) {
            return;
        }

        boolean updated = database.updateStudent(student);
        if (!updated) {
            view.showError("Student ID was not found.");
            return;
        }

        refreshTable();
        updateStorageStatus();
        view.clearForm();
        view.showMessage("Student updated successfully.");
    }

    private void deleteStudent() {
        String studentId = view.getStudentId();
        if (studentId.isEmpty()) {
            view.showError("Please enter or select a student ID to delete.");
            return;
        }

        boolean deleted = database.deleteStudent(studentId);
        if (!deleted) {
            view.showError("Student ID was not found.");
            return;
        }

        refreshTable();
        updateStorageStatus();
        view.clearForm();
        view.showMessage("Student deleted successfully.");
    }

    private void searchStudent() {
        String studentId = view.getStudentId();
        if (studentId.isEmpty()) {
            view.showError("Please enter a student ID to search.");
            return;
        }

        Student student = database.findStudentById(studentId);
        if (student == null) {
            view.showError("No student found with ID: " + studentId);
            view.clearFilter();
            return;
        }

        view.setFormStudent(student);
        view.filterByStudentId(studentId);
        view.setStatus("Showing search result for ID " + studentId);
    }

    private void resetForm() {
        view.clearForm();
        refreshTable();
        updateStorageStatus();
    }

    private boolean isValidStudent(Student student) {
        if (student.getId().isEmpty()
                || student.getName().isEmpty()
                || student.getDepartment().isEmpty()
                || student.getEmail().isEmpty()) {
            view.showError("All fields are required.");
            return false;
        }

        if (!student.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            view.showError("Please enter a valid email address.");
            return false;
        }

        return true;
    }

    private void refreshTable() {
        view.clearFilter();
        view.displayStudents(database.getAllStudents());
    }

    private void updateStorageStatus() {
        String mode = database.isMysqlEnabled() ? "MySQL connected" : "In-memory mode";
        view.setStatus(mode + " | " + view.getStudentCount() + " students");
    }

    private void exportToCsv() {
        File file = view.chooseCsvFile();
        if (file == null) {
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("ID,Name,Department,Email");
            writer.newLine();

            for (int row = 0; row < view.getStudentCount(); row++) {
                writer.write(csv(view.getTableValueAt(row, 0)) + ","
                        + csv(view.getTableValueAt(row, 1)) + ","
                        + csv(view.getTableValueAt(row, 2)) + ","
                        + csv(view.getTableValueAt(row, 3)));
                writer.newLine();
            }

            view.showMessage("CSV exported successfully.");
        } catch (IOException ex) {
            view.showError("Could not export CSV: " + ex.getMessage());
        }
    }

    private String csv(String value) {
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
