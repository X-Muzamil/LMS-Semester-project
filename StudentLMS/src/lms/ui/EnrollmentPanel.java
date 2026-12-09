package lms.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import lms.ds.DynamicArray;
import lms.ds.Queue;
import lms.ds.StudentLinkedList;
import lms.model.Course;
import lms.model.Student;
import lms.service.CourseService;
import lms.service.StudentService;
import lms.ui.components.Theme;

public class EnrollmentPanel extends JPanel {

    private CourseService courseService = new CourseService();
    private StudentService studentService = new StudentService();
    private Course[] courses = new Course[0];
    private JComboBox<String> courseBox = new JComboBox<String>();
    private DefaultTableModel availableModel = Theme.readOnlyModel(new String[]{"ID", "Roll No", "Name", "Semester"});
    private DefaultTableModel enrolledModel = Theme.readOnlyModel(new String[]{"ID", "Roll No", "Name", "Semester"});
    private JTable availableTable = new JTable(availableModel);
    private JTable enrolledTable = new JTable(enrolledModel);
    private JLabel infoLabel = Theme.muted(" ");
    private boolean loading = false;

    public EnrollmentPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.pagePanel();
        add(page, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.title("Enroll Students"), BorderLayout.NORTH);
        JPanel row = Theme.toolbar();
        row.add(new JLabel("Course:"));
        row.add(courseBox);
        top.add(row, BorderLayout.CENTER);
        top.add(infoLabel, BorderLayout.SOUTH);
        courseBox.addActionListener(e -> {
            if (!loading) {
                loadStudents();
            }
        });
        Theme.styleTable(availableTable);
        Theme.styleTable(enrolledTable);
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        left.add(Theme.heading("Not Enrolled (select one or more)"), BorderLayout.NORTH);
        left.add(new JScrollPane(availableTable), BorderLayout.CENTER);
        JButton enroll = Theme.button("Enroll Selected (Queue)", Theme.SUCCESS);
        enroll.addActionListener(e -> enrollSelected());
        JPanel leftButtons = Theme.toolbar();
        leftButtons.add(enroll);
        left.add(leftButtons, BorderLayout.SOUTH);
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setOpaque(false);
        right.add(Theme.heading("Enrolled in Course (Linked List)"), BorderLayout.NORTH);
        right.add(new JScrollPane(enrolledTable), BorderLayout.CENTER);
        JButton remove = Theme.button("Remove Selected", Theme.DANGER);
        remove.addActionListener(e -> removeSelected());
        JPanel rightButtons = Theme.toolbar();
        rightButtons.add(remove);
        right.add(rightButtons, BorderLayout.SOUTH);
        JPanel center = new JPanel(new GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.add(left);
        center.add(right);
        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        loading = true;
        courses = courseService.getAllCourses();
        courseBox.removeAllItems();
        for (int i = 0; i < courses.length; i++) {
            courseBox.addItem(courses[i].getCode() + " - " + courses[i].getName());
        }
        loading = false;
        loadStudents();
    }

    private Course selectedCourse() {
        int index = courseBox.getSelectedIndex();
        if (index < 0 || index >= courses.length) {
            return null;
        }
        return courses[index];
    }

    private void loadStudents() {
        availableModel.setRowCount(0);
        enrolledModel.setRowCount(0);
        Course course = selectedCourse();
        if (course == null) {
            infoLabel.setText("No courses available. Create a course first.");
            return;
        }
        StudentLinkedList enrolled = courseService.getEnrolledStudents(course.getId());
        DynamicArray enrolledArray = enrolled.traverse();
        for (int i = 0; i < enrolledArray.size(); i++) {
            Student s = enrolledArray.get(i);
            enrolledModel.addRow(new Object[]{s.getId(), s.getRollNumber(), s.getFullName(), s.getSemester()});
        }
        DynamicArray all = studentService.getAllStudents();
        for (int i = 0; i < all.size(); i++) {
            Student s = all.get(i);
            if (enrolled.search(s.getId()) == null) {
                availableModel.addRow(new Object[]{s.getId(), s.getRollNumber(), s.getFullName(), s.getSemester()});
            }
        }
        infoLabel.setText("Enrolled students in this course: " + enrolled.size());
    }

    private void enrollSelected() {
        Course course = selectedCourse();
        int[] rows = availableTable.getSelectedRows();
        if (course == null || rows.length == 0) {
            Theme.error(this, "Select a course and at least one student.");
            return;
        }
        Queue waiting = new Queue();
        for (int i = 0; i < rows.length; i++) {
            int id = (Integer) availableModel.getValueAt(rows[i], 0);
            Student s = studentService.findById(id);
            if (s != null) {
                waiting.enqueue(s);
            }
        }
        String summary = courseService.enrollBatch(waiting, course.getId());
        Theme.message(this, summary);
        loadStudents();
    }

    private void removeSelected() {
        Course course = selectedCourse();
        int[] rows = enrolledTable.getSelectedRows();
        if (course == null || rows.length == 0) {
            Theme.error(this, "Select a course and at least one enrolled student.");
            return;
        }
        if (!Theme.confirm(this, "Remove " + rows.length + " student(s) from this course? Their attendance and marks will be deleted.")) {
            return;
        }
        for (int i = 0; i < rows.length; i++) {
            int id = (Integer) enrolledModel.getValueAt(rows[i], 0);
            courseService.unenrollStudent(id, course.getId());
        }
        loadStudents();
    }
}
