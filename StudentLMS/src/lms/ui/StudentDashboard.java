package lms.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import lms.model.Attendance;
import lms.model.Course;
import lms.model.Marks;
import lms.model.Student;
import lms.service.AttendanceService;
import lms.service.CourseService;
import lms.service.MarksService;
import lms.service.StudentService;
import lms.ui.components.ChangePasswordPanel;
import lms.ui.components.DashboardCard;
import lms.ui.components.Sidebar;
import lms.ui.components.Theme;
import lms.util.GradeCalculator;
import lms.util.SessionManager;

public class StudentDashboard extends JFrame {

    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private Sidebar sidebar = new Sidebar("Student Panel", "University LMS");
    private CourseService courseService = new CourseService();
    private AttendanceService attendanceService = new AttendanceService();
    private MarksService marksService = new MarksService();
    private StudentService studentService = new StudentService();

    private DashboardCard coursesCard = new DashboardCard("Enrolled Courses", "0", Theme.ACCENT);
    private DashboardCard attendanceCard = new DashboardCard("Attendance", "0%", Theme.SUCCESS);
    private DashboardCard gpaCard = new DashboardCard("GPA", "0.00", Theme.WARNING);

    private Course[] courses = new Course[0];
    private DefaultTableModel courseModel = Theme.readOnlyModel(new String[]{"Code", "Course Name", "Credits", "Teacher"});
    private DefaultTableModel attendanceModel = Theme.readOnlyModel(new String[]{"Date", "Course", "Status"});
    private DefaultTableModel summaryModel = Theme.readOnlyModel(
            new String[]{"Course", "Present", "Absent", "Late", "Total Classes", "Attendance %"});
    private DefaultTableModel marksModel = Theme.readOnlyModel(new String[]{"Course", "Credits", "Assignment (10)",
            "Quiz (10)", "Midterm (30)", "Final (50)", "Total", "Percentage", "Grade", "GPA"});
    private JComboBox<String> attendanceCourseBox = new JComboBox<String>();
    private JLabel attendanceStats = Theme.heading(" ");
    private JLabel gpaLabel = Theme.heading(" ");

    private JTextField nameField = Theme.field(22);
    private JTextField emailField = Theme.field(22);
    private JTextField rollField = Theme.field(22);
    private JTextField departmentField = Theme.field(22);
    private JComboBox<String> semesterBox = new JComboBox<String>(new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
    private JTextField sectionField = Theme.field(22);

    public StudentDashboard() {
        setTitle("University LMS - Student");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JButton logout = Theme.button("Logout", Theme.DANGER);
        logout.addActionListener(e -> logout());
        add(Theme.topBar("Student Dashboard", SessionManager.getCurrentStudent().getFullName(), logout), BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        content.add(buildHome(), "home");
        content.add(buildCourses(), "courses");
        content.add(buildAttendance(), "attendance");
        content.add(buildMarks(), "marks");
        content.add(buildProfile(), "profile");
        content.add(new ChangePasswordPanel(), "password");
        sidebar.addItem("home", "Dashboard", e -> showHome());
        sidebar.addItem("courses", "My Courses", e -> {
            loadCourses();
            cards.show(content, "courses");
        });
        sidebar.addItem("attendance", "Attendance", e -> {
            loadAttendanceCourses();
            cards.show(content, "attendance");
        });
        sidebar.addItem("marks", "Marks and GPA", e -> {
            loadMarks();
            cards.show(content, "marks");
        });
        sidebar.addItem("profile", "My Profile", e -> {
            loadProfile();
            cards.show(content, "profile");
        });
        sidebar.addItem("password", "Change Password", e -> cards.show(content, "password"));
        sidebar.select("home");
        showHome();
    }

    private int studentId() {
        return SessionManager.getCurrentStudent().getId();
    }

    private JPanel buildHome() {
        JPanel page = Theme.pagePanel();
        page.add(Theme.title("Dashboard"), BorderLayout.NORTH);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        row.setOpaque(false);
        row.add(coursesCard);
        row.add(attendanceCard);
        row.add(gpaCard);
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(row, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void showHome() {
        courses = courseService.getCoursesByStudent(studentId());
        coursesCard.setValue("" + courses.length);
        int[] total = attendanceService.getStats(studentId(), 0);
        attendanceCard.setValue(GradeCalculator.format(AttendanceService.percentage(total)) + "%");
        Marks[] marks = marksService.getMarksForStudent(studentId());
        gpaCard.setValue(GradeCalculator.format(GradeCalculator.gpa(marks)));
        cards.show(content, "home");
    }

    private JPanel buildCourses() {
        JPanel page = Theme.pagePanel();
        page.add(Theme.title("My Courses"), BorderLayout.NORTH);
        JTable table = new JTable(courseModel);
        Theme.styleTable(table);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        return page;
    }

    private void loadCourses() {
        courses = courseService.getCoursesByStudent(studentId());
        courseModel.setRowCount(0);
        for (int i = 0; i < courses.length; i++) {
            courseModel.addRow(new Object[]{courses[i].getCode(), courses[i].getName(),
                    courses[i].getCreditHours(), courses[i].getTeacherName()});
        }
    }

    private JPanel buildAttendance() {
        JPanel page = Theme.pagePanel();
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.title("My Attendance"), BorderLayout.NORTH);
        JPanel row = Theme.toolbar();
        row.add(new JLabel("Course:"));
        row.add(attendanceCourseBox);
        JButton show = Theme.button("Show", Theme.ACCENT);
        show.addActionListener(e -> showAttendance());
        row.add(show);
        top.add(row, BorderLayout.CENTER);
        top.add(attendanceStats, BorderLayout.SOUTH);
        JTable history = new JTable(attendanceModel);
        JTable summary = new JTable(summaryModel);
        Theme.styleTable(history);
        Theme.styleTable(summary);
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        left.add(Theme.heading("Attendance History"), BorderLayout.NORTH);
        left.add(new JScrollPane(history), BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setOpaque(false);
        right.add(Theme.heading("Statistics by Course"), BorderLayout.NORTH);
        right.add(new JScrollPane(summary), BorderLayout.CENTER);
        JPanel center = new JPanel(new java.awt.GridLayout(1, 2, 16, 0));
        center.setOpaque(false);
        center.add(left);
        center.add(right);
        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void loadAttendanceCourses() {
        courses = courseService.getCoursesByStudent(studentId());
        attendanceCourseBox.removeAllItems();
        attendanceCourseBox.addItem("All Courses");
        for (int i = 0; i < courses.length; i++) {
            attendanceCourseBox.addItem(courses[i].getCode() + " - " + courses[i].getName());
        }
        summaryModel.setRowCount(0);
        for (int i = 0; i < courses.length; i++) {
            int[] stats = attendanceService.getStats(studentId(), courses[i].getId());
            summaryModel.addRow(new Object[]{courses[i].getCode(), stats[0], stats[1], stats[2], stats[3],
                    GradeCalculator.format(AttendanceService.percentage(stats)) + "%"});
        }
        showAttendance();
    }

    private void showAttendance() {
        int index = attendanceCourseBox.getSelectedIndex();
        int courseId = 0;
        if (index > 0 && index - 1 < courses.length) {
            courseId = courses[index - 1].getId();
        }
        Attendance[] history = attendanceService.getHistory(studentId(), courseId);
        attendanceModel.setRowCount(0);
        for (int i = 0; i < history.length; i++) {
            attendanceModel.addRow(new Object[]{history[i].getDate(), history[i].getCourseCode(), history[i].getStatus()});
        }
        int[] stats = attendanceService.getStats(studentId(), courseId);
        attendanceStats.setText("Present: " + stats[0] + "   Absent: " + stats[1] + "   Late: " + stats[2]
                + "   Total: " + stats[3] + "   Attendance: "
                + GradeCalculator.format(AttendanceService.percentage(stats)) + "% (late counts as attended)");
    }

    private JPanel buildMarks() {
        JPanel page = Theme.pagePanel();
        page.add(Theme.title("Marks, Grades and GPA"), BorderLayout.NORTH);
        JTable table = new JTable(marksModel);
        Theme.styleTable(table);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(gpaLabel, BorderLayout.SOUTH);
        return page;
    }

    private void loadMarks() {
        Marks[] marks = marksService.getMarksForStudent(studentId());
        marksModel.setRowCount(0);
        for (int i = 0; i < marks.length; i++) {
            Marks m = marks[i];
            if (m.isEntered()) {
                double percentage = GradeCalculator.percentage(m);
                marksModel.addRow(new Object[]{m.getCourseCode() + " - " + m.getCourseName(), m.getCreditHours(),
                        GradeCalculator.format(m.getAssignment()), GradeCalculator.format(m.getQuiz()),
                        GradeCalculator.format(m.getMidterm()), GradeCalculator.format(m.getFinalExam()),
                        GradeCalculator.format(GradeCalculator.total(m)), GradeCalculator.format(percentage) + "%",
                        GradeCalculator.grade(percentage), GradeCalculator.format(GradeCalculator.gradePoint(percentage))});
            } else {
                marksModel.addRow(new Object[]{m.getCourseCode() + " - " + m.getCourseName(), m.getCreditHours(),
                        "-", "-", "-", "-", "-", "-", "-", "-"});
            }
        }
        gpaLabel.setText("Overall GPA: " + GradeCalculator.format(GradeCalculator.gpa(marks))
                + "   |   Average percentage: " + GradeCalculator.format(GradeCalculator.averagePercentage(marks)) + "%");
    }

    private JPanel buildProfile() {
        JPanel page = Theme.pagePanel();
        page.add(Theme.title("My Profile"), BorderLayout.NORTH);
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        emailField.setEditable(false);
        rollField.setEditable(false);
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Full Name", nameField);
        Theme.addRow(form, 1, "Email", emailField);
        Theme.addRow(form, 2, "Roll Number", rollField);
        Theme.addRow(form, 3, "Department", departmentField);
        Theme.addRow(form, 4, "Semester", semesterBox);
        Theme.addRow(form, 5, "Section", sectionField);
        JButton save = Theme.button("Save Profile", Theme.SUCCESS);
        save.addActionListener(e -> saveProfile());
        JPanel buttons = Theme.toolbar();
        buttons.add(save);
        card.add(form, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);
        card.setPreferredSize(new java.awt.Dimension(520, 380));
        JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT));
        holder.setOpaque(false);
        holder.add(card);
        page.add(holder, BorderLayout.CENTER);
        return page;
    }

    private void loadProfile() {
        Student s = studentService.getByUserId(SessionManager.getCurrentUser().getId());
        SessionManager.setCurrentStudent(s);
        nameField.setText(s.getFullName());
        emailField.setText(s.getEmail());
        rollField.setText(s.getRollNumber());
        departmentField.setText(s.getDepartment());
        semesterBox.setSelectedItem("" + s.getSemester());
        sectionField.setText(s.getSection());
    }

    private void saveProfile() {
        String error = studentService.updateProfile(studentId(), nameField.getText(), departmentField.getText(),
                Integer.parseInt((String) semesterBox.getSelectedItem()), sectionField.getText());
        if (error != null) {
            Theme.error(this, error);
            return;
        }
        Theme.message(this, "Profile updated successfully.");
        loadProfile();
    }

    private void logout() {
        if (Theme.confirm(this, "Do you want to log out?")) {
            SessionManager.clear();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
