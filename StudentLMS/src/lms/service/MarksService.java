package lms.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import lms.db.DatabaseConnection;
import lms.model.Marks;
import lms.util.GradeCalculator;

public class MarksService {

    private static final String SELECT =
            "SELECT e.id AS enrollment_id, s.id AS student_id, s.full_name, s.roll_number, c.id AS course_id, "
            + "c.code, c.name, c.credit_hours, m.assignment, m.quiz, m.midterm, m.final_exam, m.id AS marks_id "
            + "FROM enrollments e JOIN students s ON s.id = e.student_id JOIN courses c ON c.id = e.course_id "
            + "LEFT JOIN marks m ON m.enrollment_id = e.id";

    private Marks[] query(String where, int parameter) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = DatabaseConnection.prepareScrollable(connection, SELECT + where)) {
            statement.setInt(1, parameter);
            try (ResultSet rs = statement.executeQuery()) {
                Marks[] list = new Marks[DatabaseConnection.countRows(rs)];
                int index = 0;
                while (rs.next()) {
                    Marks m = new Marks();
                    m.setEnrollmentId(rs.getInt("enrollment_id"));
                    m.setStudentId(rs.getInt("student_id"));
                    m.setStudentName(rs.getString("full_name"));
                    m.setRollNumber(rs.getString("roll_number"));
                    m.setCourseId(rs.getInt("course_id"));
                    m.setCourseCode(rs.getString("code"));
                    m.setCourseName(rs.getString("name"));
                    m.setCreditHours(rs.getInt("credit_hours"));
                    rs.getInt("marks_id");
                    boolean entered = !rs.wasNull();
                    m.setEntered(entered);
                    if (entered) {
                        m.setAssignment(rs.getDouble("assignment"));
                        m.setQuiz(rs.getDouble("quiz"));
                        m.setMidterm(rs.getDouble("midterm"));
                        m.setFinalExam(rs.getDouble("final_exam"));
                    }
                    list[index] = m;
                    index++;
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
    }

    public Marks[] getMarksForCourse(int courseId) {
        return query(" WHERE e.course_id = ?", courseId);
    }

    public Marks[] getMarksForStudent(int studentId) {
        return query(" WHERE e.student_id = ?", studentId);
    }

    public String validate(Marks m) {
        if (m.getAssignment() < 0 || m.getAssignment() > GradeCalculator.MAX_ASSIGNMENT) {
            return "Assignment marks must be between 0 and 10.";
        }
        if (m.getQuiz() < 0 || m.getQuiz() > GradeCalculator.MAX_QUIZ) {
            return "Quiz marks must be between 0 and 10.";
        }
        if (m.getMidterm() < 0 || m.getMidterm() > GradeCalculator.MAX_MIDTERM) {
            return "Midterm marks must be between 0 and 30.";
        }
        if (m.getFinalExam() < 0 || m.getFinalExam() > GradeCalculator.MAX_FINAL) {
            return "Final marks must be between 0 and 50.";
        }
        return null;
    }

    public String saveMarks(Marks m) {
        String error = validate(m);
        if (error != null) {
            return error;
        }
        String sql = "INSERT INTO marks (enrollment_id, assignment, quiz, midterm, final_exam) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE assignment = VALUES(assignment), quiz = VALUES(quiz), "
                + "midterm = VALUES(midterm), final_exam = VALUES(final_exam)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, m.getEnrollmentId());
            statement.setDouble(2, m.getAssignment());
            statement.setDouble(3, m.getQuiz());
            statement.setDouble(4, m.getMidterm());
            statement.setDouble(5, m.getFinalExam());
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }
}
