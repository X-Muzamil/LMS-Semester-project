package lms.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import lms.db.DatabaseConnection;
import lms.ds.Queue;
import lms.ds.StudentLinkedList;
import lms.model.Course;
import lms.model.Student;
import lms.util.InputValidator;

public class CourseService {

    private static final String SELECT =
            "SELECT c.id, c.code, c.name, c.credit_hours, IFNULL(c.teacher_id, 0) AS teacher_id, "
            + "IFNULL(t.full_name, 'Not Assigned') AS teacher_name, "
            + "(SELECT COUNT(*) FROM enrollments e WHERE e.course_id = c.id) AS enrolled "
            + "FROM courses c LEFT JOIN teachers t ON t.id = c.teacher_id";

    private Course[] query(String extra, int parameter) {
        String sql = SELECT + extra;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = DatabaseConnection.prepareScrollable(connection, sql)) {
            if (extra.length() > 0) {
                statement.setInt(1, parameter);
            }
            try (ResultSet rs = statement.executeQuery()) {
                Course[] list = new Course[DatabaseConnection.countRows(rs)];
                int index = 0;
                while (rs.next()) {
                    Course c = new Course();
                    c.setId(rs.getInt("id"));
                    c.setCode(rs.getString("code"));
                    c.setName(rs.getString("name"));
                    c.setCreditHours(rs.getInt("credit_hours"));
                    c.setTeacherId(rs.getInt("teacher_id"));
                    c.setTeacherName(rs.getString("teacher_name"));
                    c.setEnrolledCount(rs.getInt("enrolled"));
                    list[index] = c;
                    index++;
                }
                return list;
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
    }

    public Course[] getAllCourses() {
        return query("", 0);
    }

    public Course[] getCoursesByTeacher(int teacherId) {
        return query(" WHERE c.teacher_id = ?", teacherId);
    }

    public Course[] getCoursesByStudent(int studentId) {
        return query(" WHERE c.id IN (SELECT course_id FROM enrollments WHERE student_id = ?)", studentId);
    }

    private String validateCourse(String code, String name, int creditHours) {
        if (InputValidator.isBlank(code)) {
            return "Course code is required.";
        }
        if (InputValidator.hasSpace(code.trim()) || code.trim().length() > 20) {
            return "Course code must not contain spaces and must be short.";
        }
        String error = InputValidator.validateText(name, "Course name");
        if (error != null) {
            return error;
        }
        if (creditHours < 1 || creditHours > 6) {
            return "Credit hours must be between 1 and 6.";
        }
        return null;
    }

    public String addCourse(String code, String name, int creditHours, int teacherId) {
        String error = validateCourse(code, name, creditHours);
        if (error != null) {
            return error;
        }
        String sql = "INSERT INTO courses (code, name, credit_hours, teacher_id) VALUES (?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code.trim().toUpperCase());
            statement.setString(2, name.trim());
            statement.setInt(3, creditHours);
            if (teacherId > 0) {
                statement.setInt(4, teacherId);
            } else {
                statement.setNull(4, java.sql.Types.INTEGER);
            }
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public String updateCourse(int id, String code, String name, int creditHours, int teacherId) {
        String error = validateCourse(code, name, creditHours);
        if (error != null) {
            return error;
        }
        String sql = "UPDATE courses SET code = ?, name = ?, credit_hours = ?, teacher_id = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code.trim().toUpperCase());
            statement.setString(2, name.trim());
            statement.setInt(3, creditHours);
            if (teacherId > 0) {
                statement.setInt(4, teacherId);
            } else {
                statement.setNull(4, java.sql.Types.INTEGER);
            }
            statement.setInt(5, id);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public String deleteCourse(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM courses WHERE id = ?")) {
            statement.setInt(1, id);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public String enrollStudent(int studentId, int courseId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement check = connection.prepareStatement(
                     "SELECT id FROM enrollments WHERE student_id = ? AND course_id = ?")) {
            check.setInt(1, studentId);
            check.setInt(2, courseId);
            try (ResultSet rs = check.executeQuery()) {
                if (rs.next()) {
                    return "Student is already enrolled in this course.";
                }
            }
            try (PreparedStatement insert = connection.prepareStatement(
                    "INSERT INTO enrollments (student_id, course_id) VALUES (?, ?)")) {
                insert.setInt(1, studentId);
                insert.setInt(2, courseId);
                insert.executeUpdate();
            }
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public String enrollBatch(Queue waiting, int courseId) {
        int success = 0;
        int failed = 0;
        String details = "";
        while (!waiting.isEmpty()) {
            Student student = waiting.dequeue();
            String error = enrollStudent(student.getId(), courseId);
            if (error == null) {
                success++;
            } else {
                failed++;
                details = details + "\n- " + student.getFullName() + ": " + error;
            }
        }
        return "Enrolled: " + success + "   Failed: " + failed + details;
    }

    public String unenrollStudent(int studentId, int courseId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?")) {
            statement.setInt(1, studentId);
            statement.setInt(2, courseId);
            statement.executeUpdate();
            return null;
        } catch (SQLException e) {
            return DatabaseConnection.describe(e);
        }
    }

    public StudentLinkedList getEnrolledStudents(int courseId) {
        StudentLinkedList list = new StudentLinkedList();
        String sql = "SELECT e.id AS enrollment_id, s.id, s.user_id, s.full_name, u.email, s.roll_number, "
                + "s.department, s.semester, s.section FROM enrollments e "
                + "JOIN students s ON s.id = e.student_id JOIN users u ON u.id = s.user_id WHERE e.course_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setEnrollmentId(rs.getInt("enrollment_id"));
                    s.setId(rs.getInt("id"));
                    s.setUserId(rs.getInt("user_id"));
                    s.setFullName(rs.getString("full_name"));
                    s.setEmail(rs.getString("email"));
                    s.setRollNumber(rs.getString("roll_number"));
                    s.setDepartment(rs.getString("department"));
                    s.setSemester(rs.getInt("semester"));
                    s.setSection(rs.getString("section"));
                    list.insertAtEnd(s);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
        return list;
    }
}
