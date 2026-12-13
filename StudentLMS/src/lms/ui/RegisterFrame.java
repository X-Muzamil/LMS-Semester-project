package lms.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import lms.service.AuthenticationService;
import lms.ui.components.Theme;

public class RegisterFrame extends JFrame {

    private JTextField nameField = Theme.field(24);
    private JTextField emailField = Theme.field(24);
    private JPasswordField passwordField = Theme.passwordField(24);
    private JPasswordField confirmField = Theme.passwordField(24);
    private JTextField rollField = Theme.field(24);
    private JTextField departmentField = Theme.field(24);
    private JComboBox<String> semesterBox = new JComboBox<String>(new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
    private JTextField sectionField = Theme.field(24);
    private AuthenticationService authService = new AuthenticationService();

    public RegisterFrame() {
        setTitle("University LMS - Student Registration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 720);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(Theme.title("Student Registration"), BorderLayout.NORTH);
        heading.add(Theme.muted("Email: Gmail only. Typing only the username adds @gmail.com automatically."), BorderLayout.CENTER);
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        Theme.addRow(form, 0, "Full Name", nameField);
        Theme.addRow(form, 1, "Email", emailField);
        Theme.addRow(form, 2, "Password", Theme.passwordRow(passwordField));
        Theme.addRow(form, 3, "Confirm Password", Theme.passwordRow(confirmField));
        Theme.addRow(form, 4, "Roll Number", rollField);
        Theme.addRow(form, 5, "Department", departmentField);
        Theme.addRow(form, 6, "Semester", semesterBox);
        Theme.addRow(form, 7, "Section", sectionField);
        card.add(form, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setOpaque(false);
        JButton back = Theme.button("Back to Login", Theme.MUTED);
        back.addActionListener(e -> goToLogin());
        JButton register = Theme.button("Register", Theme.ACCENT);
        register.addActionListener(e -> register());
        buttons.add(back);
        buttons.add(register);
        root.add(heading, BorderLayout.NORTH);
        root.add(card, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        add(root);
        getRootPane().setDefaultButton(register);
    }

    private void register() {
        String error = authService.registerStudent(
                nameField.getText(),
                emailField.getText(),
                new String(passwordField.getPassword()),
                new String(confirmField.getPassword()),
                rollField.getText(),
                departmentField.getText(),
                Integer.parseInt((String) semesterBox.getSelectedItem()),
                sectionField.getText());
        if (error != null) {
            Theme.error(this, error);
            return;
        }
        Theme.message(this, "Registration successful. You can now log in.");
        goToLogin();
    }

    private void goToLogin() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}
