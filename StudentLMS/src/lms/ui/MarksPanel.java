package lms.ui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import lms.model.Course;
import lms.model.Marks;
import lms.service.CourseService;
import lms.service.MarksService;
import lms.ui.components.Theme;
import lms.util.GradeCalculator;
import lms.util.InputValidator;
import lms.util.SessionManager;

public class MarksPanel extends JPanel {

    private CourseService courseService = new CourseService();
    private MarksService marksService = new MarksService();
    private Course[] courses = new Course[0];
    private Marks[] marks = new Marks[0];
    private boolean updating = false;

    private JComboBox<String> courseBox = new JComboBox<String>();
    private JLabel summaryLabel = Theme.muted(" ");
    private DefaultTableModel model = new DefaultTableModel(new String[]{
            "Roll No", "Name", "Assignment (10)", "Quiz (10)", "Midterm (30)", "Final (50)",
            "Total", "Percentage", "Grade", "GPA"}, 0) {
        public boolean isCellEditable(int row, int column) {
            return column >= 2 && column <= 5;
        }
    };
    private JTable table = new JTable(model);

    public MarksPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.pagePanel();
        add(page, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.title("Marks and Results"), BorderLayout.NORTH);
        JPanel row = Theme.toolbar();
        row.add(new JLabel("Course:"));
        row.add(courseBox);
        JButton load = Theme.button("Load Students", Theme.ACCENT);
        load.addActionListener(e -> load());
        JButton save = Theme.button("Save Marks", Theme.SUCCESS);
        save.addActionListener(e -> save());
        row.add(load);
        row.add(save);
        top.add(row, BorderLayout.CENTER);
        top.add(summaryLabel, BorderLayout.SOUTH);
        Theme.styleTable(table);
        model.addTableModelListener(e -> {
            if (!updating && e.getType() == TableModelEvent.UPDATE && e.getColumn() >= 2 && e.getColumn() <= 5
                    && e.getFirstRow() >= 0) {
                recompute(e.getFirstRow());
            }
        });
        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(Theme.muted("Weights: Assignment 10, Quiz 10, Midterm 30, Final 50 = 100 marks. Double-click a marks cell to edit."), BorderLayout.SOUTH);
    }

    public void refresh() {
        courses = courseService.getCoursesByTeacher(SessionManager.getCurrentTeacher().getId());
        courseBox.removeAllItems();
        for (int i = 0; i < courses.length; i++) {
            courseBox.addItem(courses[i].getCode() + " - " + courses[i].getName());
        }
    }

    private void load() {
        int index = courseBox.getSelectedIndex();
        if (index < 0) {
            Theme.error(this, "You have no assigned course.");
            return;
        }
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        marks = marksService.getMarksForCourse(courses[index].getId());
        updating = true;
        model.setRowCount(0);
        for (int i = 0; i < marks.length; i++) {
            Marks m = marks[i];
            String a = m.isEntered() ? GradeCalculator.format(m.getAssignment()) : "";
            String q = m.isEntered() ? GradeCalculator.format(m.getQuiz()) : "";
            String mid = m.isEntered() ? GradeCalculator.format(m.getMidterm()) : "";
            String f = m.isEntered() ? GradeCalculator.format(m.getFinalExam()) : "";
            model.addRow(new Object[]{m.getRollNumber(), m.getStudentName(), a, q, mid, f, "", "", "", ""});
        }
        updating = false;
        for (int i = 0; i < marks.length; i++) {
            recompute(i);
        }
        updateSummary();
    }

    private double cellValue(int row, int column) {
        Object cell = model.getValueAt(row, column);
        String text = cell == null ? "" : cell.toString().trim();
        if (text.length() == 0) {
            return 0;
        }
        if (!InputValidator.isNumber(text)) {
            return -1;
        }
        return Double.parseDouble(text);
    }

    private boolean rowIsBlank(int row) {
        for (int c = 2; c <= 5; c++) {
            Object cell = model.getValueAt(row, c);
            if (cell != null && cell.toString().trim().length() > 0) {
                return false;
            }
        }
        return true;
    }

    private void recompute(int row) {
        updating = true;
        if (rowIsBlank(row)) {
            model.setValueAt("", row, 6);
            model.setValueAt("", row, 7);
            model.setValueAt("", row, 8);
            model.setValueAt("", row, 9);
        } else {
            Marks m = new Marks();
            m.setAssignment(cellValue(row, 2));
            m.setQuiz(cellValue(row, 3));
            m.setMidterm(cellValue(row, 4));
            m.setFinalExam(cellValue(row, 5));
            if (m.getAssignment() < 0 || m.getQuiz() < 0 || m.getMidterm() < 0 || m.getFinalExam() < 0
                    || marksService.validate(m) != null) {
                model.setValueAt("Invalid", row, 6);
                model.setValueAt("", row, 7);
                model.setValueAt("", row, 8);
                model.setValueAt("", row, 9);
            } else {
                double percentage = GradeCalculator.percentage(m);
                model.setValueAt(GradeCalculator.format(GradeCalculator.total(m)), row, 6);
                model.setValueAt(GradeCalculator.format(percentage) + "%", row, 7);
                model.setValueAt(GradeCalculator.grade(percentage), row, 8);
                model.setValueAt(GradeCalculator.format(GradeCalculator.gradePoint(percentage)), row, 9);
            }
        }
        updating = false;
        updateSummary();
    }

    private void updateSummary() {
        int count = 0;
        double sum = 0;
        double highest = 0;
        for (int i = 0; i < model.getRowCount(); i++) {
            Object total = model.getValueAt(i, 6);
            if (total != null && InputValidator.isNumber(total.toString())) {
                double value = Double.parseDouble(total.toString());
                count++;
                sum = sum + value;
                if (value > highest) {
                    highest = value;
                }
            }
        }
        if (count == 0) {
            summaryLabel.setText("Students: " + model.getRowCount() + " | No marks entered yet.");
        } else {
            summaryLabel.setText("Students: " + model.getRowCount() + " | With marks: " + count
                    + " | Class average: " + GradeCalculator.format(sum / count)
                    + " | Highest: " + GradeCalculator.format(highest));
        }
    }

    private void save() {
        if (marks.length == 0) {
            Theme.error(this, "Load the students first.");
            return;
        }
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }
        int saved = 0;
        for (int i = 0; i < marks.length; i++) {
            if (rowIsBlank(i)) {
                continue;
            }
            Marks m = new Marks();
            m.setEnrollmentId(marks[i].getEnrollmentId());
            m.setAssignment(cellValue(i, 2));
            m.setQuiz(cellValue(i, 3));
            m.setMidterm(cellValue(i, 4));
            m.setFinalExam(cellValue(i, 5));
            if (m.getAssignment() < 0 || m.getQuiz() < 0 || m.getMidterm() < 0 || m.getFinalExam() < 0) {
                Theme.error(this, "Row " + (i + 1) + " (" + marks[i].getStudentName() + "): marks must be numbers.");
                return;
            }
            String error = marksService.saveMarks(m);
            if (error != null) {
                Theme.error(this, "Row " + (i + 1) + " (" + marks[i].getStudentName() + "): " + error);
                return;
            }
            saved++;
        }
        Theme.message(this, "Marks saved for " + saved + " student(s).");
        load();
    }
}
