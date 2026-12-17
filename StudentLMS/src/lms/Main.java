package lms;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import lms.ui.LoginFrame;
import lms.ui.components.Theme;

public class Main {

    public static void main(String[] args) {
        Theme.apply();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            String text = error.getMessage();
            if (text == null) {
                text = error.toString();
            }
            JOptionPane.showMessageDialog(null, text, "Student LMS", JOptionPane.ERROR_MESSAGE);
        });
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
