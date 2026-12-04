package lms.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import lms.db.DatabaseConnection;
import lms.ds.AttendanceLinkedList;
import lms.model.Attendance;
import lms.util.InputValidator;

public class AttendanceService {

    public static final String NOT_MARKED = "Not Marked";

    public AttendanceLinkedList loadForCourse(int courseId, String date) {
        AttendanceLinkedList list = new AttendanceLinkedList();
        String sql = "SELECT e.id AS enrollment_id, s.id AS student_id, s.full_name, s.roll_number, a.status "
                + "FROM enrollments e JOIN students s ON s.id = e.student_id "
                + "LEFT JOIN attendance a ON a.enrollment_id = e.id AND a.att_date = ? WHERE e.course_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, date);
            statement.setInt(2, courseId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Attendance a = new Attendance();
                    a.setEnrollmentId(rs.getInt("enrollment_id"));
                    a.setStudentId(rs.getInt("student_id"));
                    a.setStudentName(rs.getString("full_name"));
                    a.setRollNumber(rs.getString("roll_number"));
                    a.setDate(date);
                    String status = rs.getString("status");
                    if (status == null) {
                        status = NOT_MARKED;
                    }
                    a.setStatus(status);
                    a.setPreviousStatus(status);
                    list.insertAtEnd(a);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
        return list;
    }

    public String save(AttendanceLinkedList list, String date) {
        String error = InputValidator.validateDate(date);
        if (error != null) {
            return error;
        }
        Attendance[] records = list.traverseForward();
        String sql = "INSERT INTO attendance (enrollment_id, att_date, status) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status)";
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < records.length; i++) {
                if (!records[i].getStatus().equals(NOT_MARKED)) {
                    statement.setInt(1, records[i].getEnrollmentId());
                    statement.setString(2, date);
                    statement.setString(3, records[i].getStatus());
                    statement.executeUpdate();
                    records[i].setPreviousStatus(records[i].getStatus());
                }
            }
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public Attendance[] getHistory(int studentId, int courseId) {
        String sql = "SELECT a.id, a.enrollment_id, a.att_date, a.status, c.code, c.name FROM attendance a "
                + "JOIN enrollments e ON e.id = a.enrollment_id JOIN courses c ON c.id = e.course_id "
                + "WHERE e.student_id = ?";
        if (courseId > 0) {
            sql = sql + " AND e.course_id = ?";
        }
        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = DatabaseConnection.prepareScrollable(connection, sql)) {
            statement.setInt(1, studentId);
            if (courseId > 0) {
                statement.setInt(2, courseId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                Attendance[] list = new Attendance[DatabaseConnection.countRows(rs)];
                int index = 0;
                while (rs.next()) {
                    Attendance a = new Attendance();
                    a.setId(rs.getInt("id"));
                    a.setEnrollmentId(rs.getInt("enrollment_id"));
                    a.setStudentId(studentId);
                    a.setDate(rs.getString("att_date"));
                    a.setStatus(rs.getString("status"));
                    a.setCourseCode(rs.getString("code"));
                    a.setCourseName(rs.getString("name"));
                    list[index] = a;
                    index++;
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
    }

    public int[] getStats(int studentId, int courseId) {
        Attendance[] history = getHistory(studentId, courseId);
        int[] stats = new int[4];
        for (int i = 0; i < history.length; i++) {
            if (history[i].getStatus().equals("Present")) {
                stats[0]++;
            } else if (history[i].getStatus().equals("Absent")) {
                stats[1]++;
            } else {
                stats[2]++;
            }
            stats[3]++;
        }
        return stats;
    }

    public static double percentage(int[] stats) {
        if (stats[3] == 0) {
            return 0;
        }
        return (stats[0] + stats[2]) * 100.0 / stats[3];
    }
}
