package lms.ui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import lms.ds.DynamicArray;
import lms.model.Course;
import lms.model.Student;
import lms.service.CourseService;
import lms.service.ReportService;
import lms.ui.components.Theme;
import lms.util.GradeCalculator;

public class ReportsPanel extends JPanel {

    private ReportService reportService = new ReportService();
    private CourseService courseService = new CourseService();
    private DefaultTableModel rankModel = Theme.readOnlyModel(
            new String[]{"Rank", "Roll No", "Name", "Department", "Average %", "GPA"});
    private DefaultTableModel courseModel = Theme.readOnlyModel(
            new String[]{"Code", "Course Name", "Credits", "Teacher", "Enrolled Students"});
    private JTable rankTable = new JTable(rankModel);
    private JTable courseTable = new JTable(courseModel);
    private JComboBox<String> methodBox = new JComboBox<String>(new String[]{
            "Top 5 - Selection Sort", "Top 5 - Heap", "Full - Bubble Sort", "Full - Selection Sort",
            "Full - Insertion Sort", "Full - Merge Sort"});
    private JLabel infoLabel = Theme.muted(" ");

    public ReportsPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.pagePanel();
        add(page, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.title("Reports"), BorderLayout.NORTH);
        JPanel row = Theme.toolbar();
        row.add(new JLabel("Student ranking:"));
        row.add(methodBox);
        JButton generate = Theme.button("Generate Report", Theme.ACCENT);
        generate.addActionListener(e -> generateRanking());
        row.add(generate);
        top.add(row, BorderLayout.CENTER);
        top.add(infoLabel, BorderLayout.SOUTH);
        Theme.styleTable(rankTable);
        Theme.styleTable(courseTable);
        JPanel rankPanel = new JPanel(new BorderLayout(0, 6));
        rankPanel.setOpaque(false);
        rankPanel.add(Theme.heading("Student Ranking Report"), BorderLayout.NORTH);
        rankPanel.add(new JScrollPane(rankTable), BorderLayout.CENTER);
        JPanel coursePanel = new JPanel(new BorderLayout(0, 6));
        coursePanel.setOpaque(false);
        coursePanel.add(Theme.heading("Course Enrollment Report"), BorderLayout.NORTH);
        coursePanel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        JPanel center = new JPanel(new java.awt.GridLayout(2, 1, 0, 12));
        center.setOpaque(false);
        center.add(rankPanel);
        center.add(coursePanel);
        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        generateRanking();
        courseModel.setRowCount(0);
        Course[] courses = courseService.getAllCourses();
        for (int i = 0; i < courses.length; i++) {
            Course c = courses[i];
            courseModel.addRow(new Object[]{c.getCode(), c.getName(), c.getCreditHours(),
                    c.getTeacherName(), c.getEnrolledCount()});
        }
    }

    private void generateRanking() {
        DynamicArray candidates = reportService.getRankedCandidates();
        int choice = methodBox.getSelectedIndex();
        DynamicArray result;
        String method;
        if (choice == 0) {
            result = reportService.topBySelectionSort(candidates, 5);
            method = "Selection Sort (5 passes)";
        } else if (choice == 1) {
            result = reportService.topByHeap(candidates, 5);
            method = "Max Heap (5 extractions)";
        } else {
            result = reportService.fullRanking(candidates, choice - 2);
            method = methodBox.getSelectedItem().toString().substring(7);
        }
        rankModel.setRowCount(0);
        for (int i = 0; i < result.size(); i++) {
            Student s = result.get(i);
            rankModel.addRow(new Object[]{i + 1, s.getRollNumber(), s.getFullName(), s.getDepartment(),
                    GradeCalculator.format(s.getAverage()), GradeCalculator.format(s.getGpa())});
        }
        infoLabel.setText("Students with marks: " + candidates.size() + " | Method: " + method);
    }
}
