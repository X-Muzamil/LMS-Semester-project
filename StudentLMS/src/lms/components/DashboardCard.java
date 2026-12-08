package lms.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DashboardCard extends JPanel {

    private JLabel valueLabel;

    public DashboardCard(String title, String value, Color color) {
        setLayout(new BorderLayout(0, 6));
        setBackground(Theme.WHITE);
        setPreferredSize(new Dimension(210, 100));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, color),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16))));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(Theme.MUTED);
        titleLabel.setFont(Theme.BOLD_FONT);
        valueLabel = new JLabel(value);
        valueLabel.setFont(Theme.TITLE_FONT);
        valueLabel.setForeground(color);
        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}
