package lms.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import lms.db.DatabaseConnection;
import lms.ds.DynamicArray;
import lms.ds.HashTable;
import lms.ds.Heap;
import lms.ds.Sorter;
import lms.model.Marks;
import lms.model.Student;
import lms.util.GradeCalculator;

public class ReportService {

    private StudentService studentService = new StudentService();
    private MarksService marksService = new MarksService();

    public int[] getDashboardCounts() {
        String[] tables = {"students", "teachers", "courses", "enrollments"};
        int[] counts = new int[4];
        try (Connection connection = DatabaseConnection.getConnection()) {
            for (int i = 0; i < tables.length; i++) {
                try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM " + tables[i]);
                     ResultSet rs = statement.executeQuery()) {
                    rs.next();
                    counts[i] = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
        return counts;
    }

    public void loadAverages(DynamicArray students) {
        HashTable lookup = new HashTable(101);
        for (int i = 0; i < students.size(); i++) {
            students.get(i).setAverage(0);
            students.get(i).setHasMarks(false);
            lookup.put(students.get(i).getId(), students.get(i));
        }
        String sql = "SELECT e.student_id, AVG(m.assignment + m.quiz + m.midterm + m.final_exam) AS average_total "
                + "FROM marks m JOIN enrollments e ON e.id = m.enrollment_id GROUP BY e.student_id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                Student s = lookup.get(rs.getInt("student_id"));
                if (s != null) {
                    s.setAverage(rs.getDouble("average_total"));
                    s.setHasMarks(true);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(DatabaseConnection.describe(e));
        }
    }

    public DynamicArray getRankedCandidates() {
        DynamicArray all = studentService.getAllStudents();
        loadAverages(all);
        DynamicArray candidates = new DynamicArray();
        for (int i = 0; i < all.size(); i++) {
            Student s = all.get(i);
            if (s.isHasMarks()) {
                Marks[] marks = marksService.getMarksForStudent(s.getId());
                s.setGpa(GradeCalculator.gpa(marks));
                candidates.add(s);
            }
        }
        return candidates;
    }

    public DynamicArray topBySelectionSort(DynamicArray candidates, int count) {
        return Sorter.selectionSortTop(candidates, count, Sorter.BY_MARKS, false);
    }

    public DynamicArray topByHeap(DynamicArray candidates, int count) {
        Heap heap = new Heap();
        for (int i = 0; i < candidates.size(); i++) {
            heap.insert(candidates.get(i));
        }
        DynamicArray top = new DynamicArray();
        while (top.size() < count && !heap.isEmpty()) {
            top.add(heap.extractMax());
        }
        return top;
    }

    public DynamicArray fullRanking(DynamicArray candidates, int algorithm) {
        DynamicArray ranked = candidates.copy();
        Sorter.sort(ranked, algorithm, Sorter.BY_MARKS, false);
        return ranked;
    }
}
