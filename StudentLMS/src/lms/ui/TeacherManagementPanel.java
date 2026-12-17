package lms.ui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import lms.ds.Searcher;
import lms.model.Teacher;
import lms.service.TeacherService;
import lms.ui.components.Theme;

public class TeacherManagementPanel extends JPanel {

    private TeacherService teacherService = new TeacherService();
    private Teacher[] teachers = new Teacher[0];
    private DefaultTableModel model = Theme.readOnlyModel(new String[]{"ID", "Full Name", "Email", "Department"});
    private JTable table = new JTable(model);
    private JTextField searchField = Theme.field(18);

    public TeacherManagementPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.pagePanel();
        add(page, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.title("Manage Teachers"), BorderLayout.NORTH);
        JPanel searchRow = Theme.toolbar();
        searchRow.add(new JLabel("Search by name:"));
        searchRow.add(searchField);
        JButton search = Theme.button("Search", Theme.ACCENT);
        search.addActionListener(e -> fillTable(searchField.getText().trim()));
        JButton all = Theme.button("Show All", Theme.MUTED);
        all.addActionListener(e -> {
            searchField.setText("");
            fillTable("");
        });
        searchRow.add(search);
        searchRow.add(all);
        top.add(searchRow, BorderLayout.CENTER);
        Theme.styleTable(table);
        JPanel buttons = Theme.toolbar();
        JButton add = Theme.button("Add Teacher", Theme.SUCCESS);
        add.addActionListener(e -> addTeacher());
        JButton edit = Theme.button("Edit Teacher", Theme.WARNING);
        edit.addActionListener(e -> editTeacher());
        JButton delete = Theme.button("Delete Teacher", Theme.DANGER);
        delete.addActionListener(e -> deleteTeacher());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);
    }

    public void refresh() {
        teachers = teacherService.getAllTeachers();
        fillTable(searchField.getText().trim());
    }

    private void fillTable(String filter) {
        model.setRowCount(0);
        for (int i = 0; i < teachers.length; i++) {
            if (filter.length() == 0 || Searcher.contains(teachers[i].getFullName(), filter)) {
                model.addRow(new Object[]{teachers[i].getId(), teachers[i].getFullName(),
                        teachers[i].getEmail(), teachers[i].getDepartment()});
            }
        }
    }

    private Teacher selectedTeacher() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.error(this, "Please select a teacher from the table first.");
            return null;
        }
        int id = (Integer) model.getValueAt(row, 0);
        for (int i = 0; i < teachers.length; i++) {
            if (teachers[i].getId() == id) {
                return teachers[i];
            }
        }
        return null;
    }

    private void addTeacher() {
        JTextField name = Theme.field(20);
        JTextField email = Theme.field(20);
        JPasswordField password = Theme.passwordField(20);
        JPasswordField confirm = Theme.passwordField(20);
        JTextField department = Theme.field(20);
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Full Name", name);
        Theme.addRow(form, 1, "Email", email);
        Theme.addRow(form, 2, "Password", Theme.passwordRow(password));
        Theme.addRow(form, 3, "Confirm Password", Theme.passwordRow(confirm));
        Theme.addRow(form, 4, "Department", department);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Add Teacher", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            String error = teacherService.addTeacher(name.getText(), email.getText(),
                    new String(password.getPassword()), new String(confirm.getPassword()), department.getText());
            if (error == null) {
                refresh();
                return;
            }
            Theme.error(this, error);
        }
    }

    private void editTeacher() {
        Teacher teacher = selectedTeacher();
        if (teacher == null) {
            return;
        }
        JTextField name = Theme.field(20);
        name.setText(teacher.getFullName());
        JTextField email = Theme.field(20);
        email.setText(teacher.getEmail());
        email.setEditable(false);
        JTextField department = Theme.field(20);
        department.setText(teacher.getDepartment());
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Full Name", name);
        Theme.addRow(form, 1, "Email", email);
        Theme.addRow(form, 2, "Department", department);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Edit Teacher", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            String error = teacherService.updateTeacher(teacher.getId(), name.getText(), department.getText());
            if (error == null) {
                refresh();
                return;
            }
            Theme.error(this, error);
        }
    }

    private void deleteTeacher() {
        Teacher teacher = selectedTeacher();
        if (teacher == null) {
            return;
        }
        if (Theme.confirm(this, "Delete teacher " + teacher.getFullName() + "? Their courses will become unassigned.")) {
            String error = teacherService.deleteTeacher(teacher.getId());
            if (error != null) {
                Theme.error(this, error);
            }
            refresh();
        }
    }
}
