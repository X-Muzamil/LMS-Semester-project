package lms.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import lms.ds.DynamicArray;
import lms.ds.StudentLinkedList;
import lms.model.Course;
import lms.model.Student;
import lms.service.CourseService;
import lms.ui.components.ChangePasswordPanel;
import lms.ui.components.DashboardCard;
import lms.ui.components.Sidebar;
import lms.ui.components.Theme;
import lms.util.SessionManager;

public class TeacherDashboard extends JFrame {

    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private Sidebar sidebar = new Sidebar("Teacher Panel", "University LMS");
    private CourseService courseService = new CourseService();
    private DashboardCard coursesCard = new DashboardCard("Assigned Courses", "0", Theme.ACCENT);
    private DashboardCard studentsCard = new DashboardCard("Enrolled Students", "0", Theme.SUCCESS);
    private Course[] courses = new Course[0];
    private DefaultTableModel courseModel = Theme.readOnlyModel(new String[]{"Code", "Course Name", "Credits", "Enrolled"});
    private DefaultTableModel studentModel = Theme.readOnlyModel(new String[]{"Roll No", "Name", "Email", "Semester", "Section"});
    private JTable courseTable = new JTable(courseModel);
    private JTable studentTable = new JTable(studentModel);
    private AttendancePanel attendancePanel = new AttendancePanel();
    private MarksPanel marksPanel = new MarksPanel();

    public TeacherDashboard() {
        setTitle("University LMS - Teacher");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JButton logout = Theme.button("Logout", Theme.DANGER);
        logout.addActionListener(e -> logout());
        add(Theme.topBar("Teacher Dashboard", SessionManager.getCurrentTeacher().getFullName(), logout), BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        content.add(buildHome(), "home");
        content.add(attendancePanel, "attendance");
        content.add(marksPanel, "marks");
        content.add(new ChangePasswordPanel(), "password");
        sidebar.addItem("home", "Dashboard", e -> showHome());
        sidebar.addItem("attendance", "Attendance", e -> {
            attendancePanel.refresh();
            cards.show(content, "attendance");
        });
        sidebar.addItem("marks", "Marks and Results", e -> {
            marksPanel.refresh();
            cards.show(content, "marks");
        });
        sidebar.addItem("password", "Change Password", e -> cards.show(content, "password"));
        sidebar.select("home");
        showHome();
    }

    private JPanel buildHome() {
        JPanel page = Theme.pagePanel();
        page.add(Theme.title("Dashboard"), BorderLayout.NORTH);
        JPanel cardsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        cardsRow.setOpaque(false);
        cardsRow.add(coursesCard);
        cardsRow.add(studentsCard);
        Theme.styleTable(courseTable);
        Theme.styleTable(studentTable);
        courseTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showStudents(courseTable.getSelectedRow());
            }
        });
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setOpaque(false);
        left.add(Theme.heading("My Courses (select one)"), BorderLayout.NORTH);
        left.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setOpaque(false);
        right.add(Theme.heading("Enrolled Students"), BorderLayout.NORTH);
        right.add(new JScrollPane(studentTable), BorderLayout.CENTER);
        JPanel tables = new JPanel(new GridLayout(1, 2, 16, 0));
        tables.setOpaque(false);
        tables.add(left);
        tables.add(right);
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(cardsRow, BorderLayout.NORTH);
        center.add(tables, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void showHome() {
        courses = courseService.getCoursesByTeacher(SessionManager.getCurrentTeacher().getId());
        courseModel.setRowCount(0);
        int total = 0;
        for (int i = 0; i < courses.length; i++) {
            courseModel.addRow(new Object[]{courses[i].getCode(), courses[i].getName(),
                    courses[i].getCreditHours(), courses[i].getEnrolledCount()});
            total = total + courses[i].getEnrolledCount();
        }
        coursesCard.setValue("" + courses.length);
        studentsCard.setValue("" + total);
        studentModel.setRowCount(0);
        if (courses.length > 0) {
            courseTable.setRowSelectionInterval(0, 0);
        }
        cards.show(content, "home");
    }

    private void showStudents(int row) {
        studentModel.setRowCount(0);
        if (row < 0 || row >= courses.length) {
            return;
        }
        StudentLinkedList enrolled = courseService.getEnrolledStudents(courses[row].getId());
        DynamicArray students = enrolled.traverse();
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            studentModel.addRow(new Object[]{s.getRollNumber(), s.getFullName(), s.getEmail(), s.getSemester(), s.getSection()});
        }
    }

    private void logout() {
        if (Theme.confirm(this, "Do you want to log out?")) {
            SessionManager.clear();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
