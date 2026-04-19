package database;

import model.Student;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all student data operations.
 *
 * The class tries to connect to MySQL first. If MySQL or the JDBC driver is not
 * available, it automatically uses an in-memory list so the application still
 * runs for learning and demonstration.
 */
public class StudentDatabase {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/student_management";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private Connection connection;
    private boolean mysqlEnabled;
    private final List<Student> memoryStudents = new ArrayList<>();

    public StudentDatabase() {
        connectToMySql();
    }

    private void connectToMySql() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createTableIfNeeded();
            mysqlEnabled = true;
        } catch (ClassNotFoundException | SQLException ex) {
            mysqlEnabled = false;
            seedMemoryData();
        }
    }

    private void createTableIfNeeded() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS students (
                    id VARCHAR(30) PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    department VARCHAR(100) NOT NULL,
                    email VARCHAR(120) NOT NULL
                )
                """;

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private void seedMemoryData() {
        if (!memoryStudents.isEmpty()) {
            return;
        }

        memoryStudents.add(new Student("S101", "Aarav Sharma", "Computer Science", "aarav@example.com"));
        memoryStudents.add(new Student("S102", "Maya Singh", "Information Technology", "maya@example.com"));
        memoryStudents.add(new Student("S103", "Rohan Das", "Electronics", "rohan@example.com"));
    }

    public boolean isMysqlEnabled() {
        return mysqlEnabled;
    }

    public boolean addStudent(Student student) {
        if (mysqlEnabled) {
            return addStudentToMySql(student);
        }

        if (findStudentById(student.getId()) != null) {
            return false;
        }

        memoryStudents.add(student);
        return true;
    }

    private boolean addStudentToMySql(Student student) {
        String sql = "INSERT INTO students (id, name, department, email) VALUES (?, ?, ?, ?)";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, student.getId());
            preparedStatement.setString(2, student.getName());
            preparedStatement.setString(3, student.getDepartment());
            preparedStatement.setString(4, student.getEmail());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }

    public boolean updateStudent(Student student) {
        if (mysqlEnabled) {
            return updateStudentInMySql(student);
        }

        Student existingStudent = findStudentById(student.getId());
        if (existingStudent == null) {
            return false;
        }

        existingStudent.setName(student.getName());
        existingStudent.setDepartment(student.getDepartment());
        existingStudent.setEmail(student.getEmail());
        return true;
    }

    private boolean updateStudentInMySql(Student student) {
        String sql = "UPDATE students SET name = ?, department = ?, email = ? WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, student.getName());
            preparedStatement.setString(2, student.getDepartment());
            preparedStatement.setString(3, student.getEmail());
            preparedStatement.setString(4, student.getId());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }

    public boolean deleteStudent(String id) {
        if (mysqlEnabled) {
            return deleteStudentFromMySql(id);
        }

        return memoryStudents.removeIf(student -> student.getId().equalsIgnoreCase(id));
    }

    private boolean deleteStudentFromMySql(String id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, id);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException ex) {
            return false;
        }
    }

    public Student findStudentById(String id) {
        if (mysqlEnabled) {
            return findStudentByIdInMySql(id);
        }

        for (Student student : memoryStudents) {
            if (student.getId().equalsIgnoreCase(id)) {
                return student;
            }
        }

        return null;
    }

    private Student findStudentByIdInMySql(String id) {
        String sql = "SELECT id, name, department, email FROM students WHERE id = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToStudent(resultSet);
                }
            }
        } catch (SQLException ex) {
            return null;
        }

        return null;
    }

    public List<Student> getAllStudents() {
        if (mysqlEnabled) {
            return getAllStudentsFromMySql();
        }

        return new ArrayList<>(memoryStudents);
    }

    private List<Student> getAllStudentsFromMySql() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, department, email FROM students";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                students.add(mapRowToStudent(resultSet));
            }
        } catch (SQLException ex) {
            return students;
        }

        return students;
    }

    private Student mapRowToStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getString("id"),
                resultSet.getString("name"),
                resultSet.getString("department"),
                resultSet.getString("email")
        );
    }
}
