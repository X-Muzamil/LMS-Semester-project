package lms.ui.components;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;

public class Sidebar extends JPanel {

    public Sidebar(String heading, String subHeading) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.SIDEBAR);
        setPreferredSize(new Dimension(220, 600));
        setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        JLabel title = new JLabel(heading);
        title.setFont(Theme.HEADING_FONT);
        title.setForeground(java.awt.Color.WHITE);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        JLabel sub = new JLabel(subHeading);
        sub.setFont(Theme.NORMAL_FONT);
        sub.setForeground(new java.awt.Color(156, 163, 175));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(BorderFactory.createEmptyBorder(2, 20, 0, 0));
        add(title);
        add(sub);
        add(Box.createRigidArea(new Dimension(0, 24)));
    }

    public void addItem(final String key, String text, final ActionListener listener) {
        final JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setActionCommand(key);
        button.setFont(Theme.BOLD_FONT);
        button.setForeground(java.awt.Color.WHITE);
        button.setBackground(Theme.SIDEBAR);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 12));
        button.setMaximumSize(new Dimension(220, 44));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.addActionListener(e -> {
            select(key);
            listener.actionPerformed(e);
        });
        add(button);
    }

    public void select(String key) {
        Component[] items = getComponents();
        for (int i = 0; i < items.length; i++) {
            if (items[i] instanceof JButton) {
                JButton button = (JButton) items[i];
                if (button.getActionCommand().equals(key)) {
                    button.setBackground(Theme.SIDEBAR_ACTIVE);
                } else {
                    button.setBackground(Theme.SIDEBAR);
                }
            }
        }
    }
}
