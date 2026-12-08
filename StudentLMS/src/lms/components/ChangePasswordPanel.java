package lms.ui.components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import lms.service.AuthenticationService;
import lms.util.SessionManager;

public class ChangePasswordPanel extends JPanel {

    private JPasswordField oldField = Theme.passwordField(20);
    private JPasswordField newField = Theme.passwordField(20);
    private JPasswordField confirmField = Theme.passwordField(20);
    private AuthenticationService authService = new AuthenticationService();

    public ChangePasswordPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 24, 20, 24));
        add(Theme.title("Change Password"), BorderLayout.NORTH);
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Current Password", Theme.passwordRow(oldField));
        Theme.addRow(form, 1, "New Password", Theme.passwordRow(newField));
        Theme.addRow(form, 2, "Confirm Password", Theme.passwordRow(confirmField));
        JButton save = Theme.button("Change Password", Theme.ACCENT);
        save.addActionListener(e -> changePassword());
        JPanel buttonRow = Theme.toolbar();
        buttonRow.add(save);
        card.add(Theme.muted("At least 8 characters with a letter, a number and a special character. No spaces."), BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(buttonRow, BorderLayout.SOUTH);
        JPanel holder = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        holder.setOpaque(false);
        card.setPreferredSize(new Dimension(520, 300));
        holder.add(card);
        add(holder, BorderLayout.CENTER);
    }

    private void changePassword() {
        String oldPassword = new String(oldField.getPassword());
        String newPassword = new String(newField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String error = authService.changePassword(SessionManager.getCurrentUser().getId(), oldPassword, newPassword, confirm);
        if (error != null) {
            Theme.error(this, error);
        } else {
            Theme.message(this, "Password changed successfully.");
            oldField.setText("");
            newField.setText("");
            confirmField.setText("");
        }
    }
}
