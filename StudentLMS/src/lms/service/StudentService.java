package lms.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import lms.db.DatabaseConnection;
import lms.ds.DynamicArray;
import lms.ds.HashTable;
import lms.model.Student;
import lms.util.InputValidator;

public class StudentService {

    private static final String SELECT =
            "SELECT s.id, s.user_id, s.full_name, u.email, s.roll_number, s.department, s.semester, s.section "
            + "FROM students s JOIN users u ON u.id = s.user_id";

    private HashTable studentTable = new HashTable(101);
    private AuthenticationService authService = new AuthenticationService();

    private Student readStudent(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setUserId(rs.getInt("user_id"));
        s.setFullName(rs.getString("full_name"));
        s.setEmail(rs.getString("email"));
        s.setRollNumber(rs.getString("roll_number"));
        s.setDepartment(rs.getString("department"));
        s.setSemester(rs.getInt("semester"));
        s.setSection(rs.getString("section"));
        return s;
    }

    public DynamicArray getAllStudents() {
        DynamicArray list = new DynamicArray();
        studentTable = new HashTable(101);
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(SELECT);
            ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Student s = readStudent(rs);
                list.add(s);
                studentTable.put(s.getId(), s);
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
        return list;
    }

    public Student findById(int id) {
        Student cached = studentTable.get(id);
        if (cached != null) {
            return cached;
        }
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE s.id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    Student s = readStudent(rs);
                    studentTable.put(s.getId(), s);
                    return s;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
        return null;
    }

    public Student getByUserId(int userId) {
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE s.user_id = ?")) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readStudent(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
        return null;
    }

    public String addStudent(String fullName, String email, String password, String confirm,
                        String roll, String department, int semester, String section) {
        return authService.registerStudent(fullName, email, password, confirm, roll, department, semester, section);
    }

    public String updateStudent(int id, String fullName, String roll, String department, int semester, String section) {
        String error = InputValidator.validateName(fullName);
        if (error == null) {
            error = InputValidator.validateRoll(roll);
        }
        if (error == null) {
            error = InputValidator.validateText(department, "Department");
        }
        if (error == null) {
            error = InputValidator.validateSemester(semester);
        }
        if (error == null) {
            error = InputValidator.validateText(section, "Section");
        }
        if (error == null && authService.rollExists(roll.trim(), id)) {
            error = "This roll number is already used by another student.";
        }
        if (error != null) {
            return error;
        }
        String sql = "UPDATE students SET full_name = ?, roll_number = ?, department = ?, semester = ?, section = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName.trim());
            statement.setString(2, roll.trim());
            statement.setString(3, department.trim());
            statement.setInt(4, semester);
            statement.setString(5, section.trim());
            statement.setInt(6, id);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public String updateProfile(int id, String fullName, String department, int semester, String section) {
        String error = InputValidator.validateName(fullName);
        if (error == null) {
            error = InputValidator.validateText(department, "Department");
        }
        if (error == null) {
            error = InputValidator.validateSemester(semester);
        }
        if (error == null) {
            error = InputValidator.validateText(section, "Section");
        }
        if (error != null) {
            return error;
        }
        String sql = "UPDATE students SET full_name = ?, department = ?, semester = ?, section = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fullName.trim());
            statement.setString(2, department.trim());
            statement.setInt(3, semester);
            statement.setString(4, section.trim());
            statement.setInt(5, id);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public String deleteStudent(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM users WHERE id = (SELECT user_id FROM students WHERE id = ?)")) {
            statement.setInt(1, id);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }
}
