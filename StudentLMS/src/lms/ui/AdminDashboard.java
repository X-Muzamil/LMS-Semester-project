package lms.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import lms.service.ReportService;
import lms.ui.components.DashboardCard;
import lms.ui.components.Sidebar;
import lms.ui.components.Theme;
import lms.util.SessionManager;

public class AdminDashboard extends JFrame {

    private CardLayout cards = new CardLayout();
    private JPanel content = new JPanel(cards);
    private Sidebar sidebar = new Sidebar("Admin Panel", "University LMS");
    private ReportService reportService = new ReportService();
    private DashboardCard studentsCard = new DashboardCard("Total Students", "0", Theme.ACCENT);
    private DashboardCard teachersCard = new DashboardCard("Total Teachers", "0", Theme.SUCCESS);
    private DashboardCard coursesCard = new DashboardCard("Total Courses", "0", Theme.WARNING);
    private DashboardCard enrollmentsCard = new DashboardCard("Total Enrollments", "0", Theme.DANGER);
    private StudentManagementPanel studentPanel = new StudentManagementPanel();
    private TeacherManagementPanel teacherPanel = new TeacherManagementPanel();
    private CourseManagementPanel coursePanel = new CourseManagementPanel();
    private EnrollmentPanel enrollmentPanel = new EnrollmentPanel();
    private ReportsPanel reportsPanel = new ReportsPanel();

    public AdminDashboard() {
        setTitle("University LMS - Administrator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JButton logout = Theme.button("Logout", Theme.DANGER);
        logout.addActionListener(e -> logout());
        add(Theme.topBar("Administrator Dashboard", SessionManager.getCurrentUser().getEmail(), logout), BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        content.add(buildHome(), "home");
        content.add(studentPanel, "students");
        content.add(teacherPanel, "teachers");
        content.add(coursePanel, "courses");
        content.add(enrollmentPanel, "enrollments");
        content.add(reportsPanel, "reports");
        sidebar.addItem("home", "Dashboard", e -> showHome());
        sidebar.addItem("students", "Students", e -> {
            studentPanel.refresh();
            cards.show(content, "students");
        });
        sidebar.addItem("teachers", "Teachers", e -> {
            teacherPanel.refresh();
            cards.show(content, "teachers");
        });
        sidebar.addItem("courses", "Courses", e -> {
            coursePanel.refresh();
            cards.show(content, "courses");
        });
        sidebar.addItem("enrollments", "Enrollments", e -> {
            enrollmentPanel.refresh();
            cards.show(content, "enrollments");
        });
        sidebar.addItem("reports", "Reports", e -> {
            reportsPanel.refresh();
            cards.show(content, "reports");
        });
        sidebar.select("home");
        showHome();
    }

    private JPanel buildHome() {
        JPanel page = Theme.pagePanel();
        page.add(Theme.title("Dashboard"), BorderLayout.NORTH);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 16));
        row.setOpaque(false);
        row.add(studentsCard);
        row.add(teachersCard);
        row.add(coursesCard);
        row.add(enrollmentsCard);
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(row, BorderLayout.NORTH);
        JPanel help = Theme.card();
        help.setLayout(new BorderLayout());
        help.add(Theme.muted("Use the menu on the left to manage students, teachers, courses, enrollments and reports."), BorderLayout.NORTH);
        center.add(help, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void showHome() {
        int[] counts = reportService.getDashboardCounts();
        studentsCard.setValue("" + counts[0]);
        teachersCard.setValue("" + counts[1]);
        coursesCard.setValue("" + counts[2]);
        enrollmentsCard.setValue("" + counts[3]);
        cards.show(content, "home");
    }

    private void logout() {
        if (Theme.confirm(this, "Do you want to log out?")) {
            SessionManager.clear();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
