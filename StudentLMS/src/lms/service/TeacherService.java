package lms.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import lms.db.DatabaseConnection;
import lms.model.Teacher;
import lms.util.InputValidator;

public class TeacherService {

    private static final String SELECT =
            "SELECT t.id, t.user_id, t.full_name, u.email, t.department FROM teachers t JOIN users u ON u.id = t.user_id";

    private AuthenticationService authService = new AuthenticationService();

    private Teacher readTeacher(ResultSet rs) throws SQLException {
        Teacher t = new Teacher();
        t.setId(rs.getInt("id"));
        t.setUserId(rs.getInt("user_id"));
        t.setFullName(rs.getString("full_name"));
        t.setEmail(rs.getString("email"));
        t.setDepartment(rs.getString("department"));
        return t;
    }

    public Teacher[] getAllTeachers() {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = DatabaseConnection.prepareScrollable(connection, SELECT);
             ResultSet rs = statement.executeQuery()) {
            Teacher[] list = new Teacher[DatabaseConnection.countRows(rs)];
            int index = 0;
            while (rs.next()) {
                list[index] = readTeacher(rs);
                index++;
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
    }

    public Teacher getByUserId(int userId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT + " WHERE t.user_id = ?")) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return readTeacher(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
        return null;
    }

    public String addTeacher(String fullName, String email, String password, String confirm, String department) {
        return authService.registerTeacher(fullName, email, password, confirm, department);
    }

    public String updateTeacher(int id, String fullName, String department) {
        String error = InputValidator.validateName(fullName);
        if (error == null) {
            error = InputValidator.validateText(department, "Department");
        }
        if (error != null) {
            return error;
        }
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE teachers SET full_name = ?, department = ? WHERE id = ?")) {
            statement.setString(1, fullName.trim());
            statement.setString(2, department.trim());
            statement.setInt(3, id);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public String deleteTeacher(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM users WHERE id = (SELECT user_id FROM teachers WHERE id = ?)")) {
            statement.setInt(1, id);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }
}
