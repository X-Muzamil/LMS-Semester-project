package lms.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import lms.model.Student;
import lms.model.Teacher;
import lms.model.User;
import lms.service.AuthenticationService;
import lms.service.StudentService;
import lms.service.TeacherService;
import lms.ui.components.Theme;
import lms.util.SessionManager;

public class LoginFrame extends JFrame {

    private JTextField emailField = Theme.field(22);
    private JPasswordField passwordField = Theme.passwordField(22);
    private JLabel statusLabel = new JLabel(" ");
    private JButton loginButton;
    private AuthenticationService authService = new AuthenticationService();

    public LoginFrame() {
        setTitle("University LMS - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setLayout(new java.awt.GridLayout(1, 2));
        add(buildBanner());
        add(buildForm());
        getRootPane().setDefaultButton(loginButton);
    }

    private JPanel buildBanner() {
        JPanel banner = new JPanel();
        banner.setBackground(Theme.PRIMARY);
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(BorderFactory.createEmptyBorder(150, 40, 40, 40));
        JLabel title = new JLabel("University LMS");
        title.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 36));
        title.setForeground(java.awt.Color.WHITE);
        JLabel line1 = new JLabel("Learning Management System");
        line1.setForeground(new java.awt.Color(191, 219, 254));
        line1.setFont(Theme.HEADING_FONT);
        JLabel line2 = new JLabel("Courses, attendance, marks and results in one place.");
        line2.setForeground(new java.awt.Color(191, 219, 254));
        banner.add(title);
        banner.add(javax.swing.Box.createRigidArea(new Dimension(0, 10)));
        banner.add(line1);
        banner.add(javax.swing.Box.createRigidArea(new Dimension(0, 8)));
        banner.add(line2);
        return banner;
    }

    private JPanel buildForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BACKGROUND);
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.setPreferredSize(new Dimension(380, 380));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Theme.title("Welcome Back"));
        heading.add(Theme.muted("Sign in to continue"));
        JPanel form = Theme.formPanel();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(8, 0, 2, 0);
        form.add(new JLabel("Email (username or Gmail address)"), c);
        c.gridy = 1;
        form.add(emailField, c);
        c.gridy = 2;
        form.add(new JLabel("Password"), c);
        c.gridy = 3;
        form.add(Theme.passwordRow(passwordField), c);
        c.gridy = 4;
        statusLabel.setForeground(Theme.DANGER);
        form.add(statusLabel, c);
        loginButton = Theme.button("Login", Theme.ACCENT);
        loginButton.addActionListener(e -> login());
        c.gridy = 5;
        c.insets = new Insets(8, 0, 8, 0);
        form.add(loginButton, c);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        bottom.setOpaque(false);
        bottom.add(Theme.muted("New student?"));
        JButton register = Theme.linkButton("Create an account");
        register.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
        bottom.add(register);
        card.add(heading, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        outer.add(card);
        return outer;
    }

    private void login() {
        statusLabel.setText(" ");
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());
        if (email.trim().length() == 0 || password.length() == 0) {
            statusLabel.setText("Please enter your email and password.");
            return;
        }
        User user = authService.login(email, password);
        if (user == null) {
            statusLabel.setText("Invalid email or password.");
            return;
        }
        SessionManager.setCurrentUser(user);
        if (user.getRole().equals("ADMIN")) {
            new AdminDashboard().setVisible(true);
        } else if (user.getRole().equals("TEACHER")) {
            Teacher teacher = new TeacherService().getByUserId(user.getId());
            if (teacher == null) {
                statusLabel.setText("Teacher profile was not found.");
                return;
            }
            SessionManager.setCurrentTeacher(teacher);
            new TeacherDashboard().setVisible(true);
        } else {
            Student student = new StudentService().getByUserId(user.getId());
            if (student == null) {
                statusLabel.setText("Student profile was not found.");
                return;
            }
            SessionManager.setCurrentStudent(student);
            new StudentDashboard().setVisible(true);
        }
        dispose();
    }
}
