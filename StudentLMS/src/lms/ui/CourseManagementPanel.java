package lms.ui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import lms.model.Course;
import lms.model.Teacher;
import lms.service.CourseService;
import lms.service.TeacherService;
import lms.ui.components.Theme;

public class CourseManagementPanel extends JPanel {

    private CourseService courseService = new CourseService();
    private TeacherService teacherService = new TeacherService();
    private Course[] courses = new Course[0];
    private Teacher[] teachers = new Teacher[0];
    private DefaultTableModel model = Theme.readOnlyModel(
            new String[]{"ID", "Code", "Course Name", "Credits", "Teacher", "Enrolled"});
    private JTable table = new JTable(model);

    public CourseManagementPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.pagePanel();
        add(page, BorderLayout.CENTER);
        page.add(Theme.title("Manage Courses"), BorderLayout.NORTH);
        Theme.styleTable(table);
        JPanel buttons = Theme.toolbar();
        JButton add = Theme.button("Add Course", Theme.SUCCESS);
        add.addActionListener(e -> addCourse());
        JButton edit = Theme.button("Edit Course", Theme.WARNING);
        edit.addActionListener(e -> editCourse());
        JButton assign = Theme.button("Assign Teacher", Theme.ACCENT);
        assign.addActionListener(e -> assignTeacher());
        JButton delete = Theme.button("Delete Course", Theme.DANGER);
        delete.addActionListener(e -> deleteCourse());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(assign);
        buttons.add(delete);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);
    }

    public void refresh() {
        courses = courseService.getAllCourses();
        teachers = teacherService.getAllTeachers();
        model.setRowCount(0);
        for (int i = 0; i < courses.length; i++) {
            Course c = courses[i];
            model.addRow(new Object[]{c.getId(), c.getCode(), c.getName(), c.getCreditHours(),
                    c.getTeacherName(), c.getEnrolledCount()});
        }
    }

    private Course selectedCourse() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.error(this, "Please select a course from the table first.");
            return null;
        }
        int id = (Integer) model.getValueAt(row, 0);
        for (int i = 0; i < courses.length; i++) {
            if (courses[i].getId() == id) {
                return courses[i];
            }
        }
        return null;
    }

    private JComboBox<String> teacherBox(int selectedTeacherId) {
        JComboBox<String> box = new JComboBox<String>();
        box.addItem("Not Assigned");
        for (int i = 0; i < teachers.length; i++) {
            box.addItem(teachers[i].getFullName() + " (" + teachers[i].getDepartment() + ")");
            if (teachers[i].getId() == selectedTeacherId) {
                box.setSelectedIndex(i + 1);
            }
        }
        return box;
    }

    private int teacherIdAt(int comboIndex) {
        if (comboIndex <= 0) {
            return 0;
        }
        return teachers[comboIndex - 1].getId();
    }

    private void addCourse() {
        JTextField code = Theme.field(20);
        JTextField name = Theme.field(20);
        JComboBox<String> credits = new JComboBox<String>(new String[]{"1", "2", "3", "4", "5", "6"});
        credits.setSelectedItem("3");
        JComboBox<String> teacher = teacherBox(0);
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Course Code", code);
        Theme.addRow(form, 1, "Course Name", name);
        Theme.addRow(form, 2, "Credit Hours", credits);
        Theme.addRow(form, 3, "Teacher", teacher);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Add Course", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            String error = courseService.addCourse(code.getText(), name.getText(),
                    Integer.parseInt((String) credits.getSelectedItem()), teacherIdAt(teacher.getSelectedIndex()));
            if (error == null) {
                refresh();
                return;
            }
            Theme.error(this, error);
        }
    }

    private void editCourse() {
        Course course = selectedCourse();
        if (course == null) {
            return;
        }
        JTextField code = Theme.field(20);
        code.setText(course.getCode());
        JTextField name = Theme.field(20);
        name.setText(course.getName());
        JComboBox<String> credits = new JComboBox<String>(new String[]{"1", "2", "3", "4", "5", "6"});
        credits.setSelectedItem("" + course.getCreditHours());
        JComboBox<String> teacher = teacherBox(course.getTeacherId());
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Course Code", code);
        Theme.addRow(form, 1, "Course Name", name);
        Theme.addRow(form, 2, "Credit Hours", credits);
        Theme.addRow(form, 3, "Teacher", teacher);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Edit Course", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            String error = courseService.updateCourse(course.getId(), code.getText(), name.getText(),
                    Integer.parseInt((String) credits.getSelectedItem()), teacherIdAt(teacher.getSelectedIndex()));
            if (error == null) {
                refresh();
                return;
            }
            Theme.error(this, error);
        }
    }

    private void assignTeacher() {
        Course course = selectedCourse();
        if (course == null) {
            return;
        }
        JComboBox<String> teacher = teacherBox(course.getTeacherId());
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Course", new javax.swing.JLabel(course.getCode() + " - " + course.getName()));
        Theme.addRow(form, 1, "Teacher", teacher);
        int answer = JOptionPane.showConfirmDialog(this, form, "Assign Teacher", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer == JOptionPane.OK_OPTION) {
            String error = courseService.updateCourse(course.getId(), course.getCode(), course.getName(),
                    course.getCreditHours(), teacherIdAt(teacher.getSelectedIndex()));
            if (error != null) {
                Theme.error(this, error);
            }
            refresh();
        }
    }

    private void deleteCourse() {
        Course course = selectedCourse();
        if (course == null) {
            return;
        }
        if (Theme.confirm(this, "Delete course " + course.getCode() + "? Enrollments, attendance and marks will also be deleted.")) {
            String error = courseService.deleteCourse(course.getId());
            if (error != null) {
                Theme.error(this, error);
            }
            refresh();
        }
    }
}
