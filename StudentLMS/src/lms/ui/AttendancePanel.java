package lms.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import lms.ds.AttendanceLinkedList;
import lms.ds.Stack;
import lms.model.Attendance;
import lms.model.Course;
import lms.service.AttendanceService;
import lms.service.CourseService;
import lms.ui.components.Theme;
import lms.util.InputValidator;
import lms.util.SessionManager;

public class AttendancePanel extends JPanel {

    private CourseService courseService = new CourseService();
    private AttendanceService attendanceService = new AttendanceService();
    private Course[] courses = new Course[0];
    private AttendanceLinkedList list = new AttendanceLinkedList();
    private Stack undoStack = new Stack();
    private Attendance[] rows = new Attendance[0];
    private String loadedDate = "";
    private boolean adjusting = false;

    private JComboBox<String> courseBox = new JComboBox<String>();
    private javax.swing.JTextField dateField = Theme.field(10);
    private JLabel nameLabel = new JLabel("No student loaded");
    private JLabel rollLabel = Theme.muted(" ");
    private JLabel positionLabel = Theme.muted(" ");
    private JLabel statusLabel = new JLabel(" ");
    private JLabel stackLabel = Theme.muted("Undo stack: 0");
    private DefaultTableModel model = Theme.readOnlyModel(new String[]{"Roll No", "Name", "Status"});
    private JTable table = new JTable(model);
    private JButton previous;
    private JButton next;

    public AttendancePanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.pagePanel();
        add(page, BorderLayout.CENTER);
        dateField.setText(java.time.LocalDate.now().toString());

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.title("Mark Attendance"), BorderLayout.NORTH);
        JPanel row = Theme.toolbar();
        row.add(new JLabel("Course:"));
        row.add(courseBox);
        row.add(new JLabel("Date (yyyy-mm-dd):"));
        row.add(dateField);
        JButton load = Theme.button("Load Students", Theme.ACCENT);
        load.addActionListener(e -> load());
        row.add(load);
        top.add(row, BorderLayout.CENTER);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 10));
        nameLabel.setFont(Theme.TITLE_FONT);
        nameLabel.setForeground(Theme.TEXT);
        statusLabel.setFont(Theme.HEADING_FONT);
        JPanel info = new JPanel(new GridLayout(4, 1, 0, 4));
        info.setOpaque(false);
        info.add(positionLabel);
        info.add(nameLabel);
        info.add(rollLabel);
        info.add(statusLabel);
        JPanel markRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        markRow.setOpaque(false);
        JButton present = Theme.button("Present", Theme.SUCCESS);
        present.addActionListener(e -> mark("Present"));
        JButton absent = Theme.button("Absent", Theme.DANGER);
        absent.addActionListener(e -> mark("Absent"));
        JButton late = Theme.button("Late", Theme.WARNING);
        late.addActionListener(e -> mark("Late"));
        markRow.add(present);
        markRow.add(absent);
        markRow.add(late);
        JPanel navRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        navRow.setOpaque(false);
        previous = Theme.button("< Previous", Theme.PRIMARY);
        previous.addActionListener(e -> {
            list.movePrevious();
            showCurrent();
        });
        next = Theme.button("Next >", Theme.PRIMARY);
        next.addActionListener(e -> {
            list.moveNext();
            showCurrent();
        });
        JButton undo = Theme.button("Undo Last", Theme.MUTED);
        undo.addActionListener(e -> undo());
        JButton save = Theme.button("Save Attendance", Theme.SUCCESS);
        save.addActionListener(e -> save());
        navRow.add(previous);
        navRow.add(next);
        navRow.add(undo);
        navRow.add(save);
        navRow.add(stackLabel);
        JPanel controls = new JPanel(new GridLayout(2, 1));
        controls.setOpaque(false);
        controls.add(markRow);
        controls.add(navRow);
        card.add(info, BorderLayout.CENTER);
        card.add(controls, BorderLayout.SOUTH);

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !adjusting) {
                int index = table.getSelectedRow();
                if (index >= 0 && index < rows.length) {
                    list.moveTo(rows[index].getStudentId());
                    showCurrent();
                }
            }
        });

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(card, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        showCurrent();
    }

    public void refresh() {
        courses = courseService.getCoursesByTeacher(SessionManager.getCurrentTeacher().getId());
        courseBox.removeAllItems();
        for (int i = 0; i < courses.length; i++) {
            courseBox.addItem(courses[i].getCode() + " - " + courses[i].getName());
        }
    }

    private void load() {
        int index = courseBox.getSelectedIndex();
        if (index < 0) {
            Theme.error(this, "You have no assigned course.");
            return;
        }
        String date = dateField.getText().trim();
        String error = InputValidator.validateDate(date);
        if (error != null) {
            Theme.error(this, error);
            return;
        }
        if (!undoStack.isEmpty() && !Theme.confirm(this, "You have unsaved changes. Discard them and load again?")) {
            return;
        }
        list = attendanceService.loadForCourse(courses[index].getId(), date);
        undoStack.clear();
        loadedDate = date;
        if (list.size() == 0) {
            Theme.message(this, "No students are enrolled in this course.");
        }
        fillTable();
        showCurrent();
    }

    private void fillTable() {
        adjusting = true;
        rows = list.traverseForward();
        model.setRowCount(0);
        for (int i = 0; i < rows.length; i++) {
            model.addRow(new Object[]{rows[i].getRollNumber(), rows[i].getStudentName(), rows[i].getStatus()});
        }
        adjusting = false;
    }

    private void showCurrent() {
        Attendance current = list.getCurrent();
        if (current == null) {
            nameLabel.setText("No student loaded");
            rollLabel.setText(" ");
            positionLabel.setText(" ");
            statusLabel.setText(" ");
        } else {
            nameLabel.setText(current.getStudentName());
            rollLabel.setText("Roll No: " + current.getRollNumber());
            positionLabel.setText("Student " + list.currentPosition() + " of " + list.size() + "   |   Date: " + loadedDate);
            statusLabel.setText("Status: " + current.getStatus());
            if (current.getStatus().equals("Present")) {
                statusLabel.setForeground(Theme.SUCCESS);
            } else if (current.getStatus().equals("Absent")) {
                statusLabel.setForeground(Theme.DANGER);
            } else if (current.getStatus().equals("Late")) {
                statusLabel.setForeground(Theme.WARNING);
            } else {
                statusLabel.setForeground(Theme.MUTED);
            }
            adjusting = true;
            int position = list.currentPosition() - 1;
            if (position >= 0 && position < table.getRowCount()) {
                table.setRowSelectionInterval(position, position);
            }
            adjusting = false;
        }
        previous.setEnabled(list.hasPrevious());
        next.setEnabled(list.hasNext());
        stackLabel.setText("Undo stack: " + undoStack.size());
    }

    private void mark(String status) {
        Attendance current = list.getCurrent();
        if (current == null) {
            Theme.error(this, "Load the students first.");
            return;
        }
        Attendance record = new Attendance();
        record.setStudentId(current.getStudentId());
        record.setStudentName(current.getStudentName());
        record.setPreviousStatus(current.getStatus());
        record.setStatus(status);
        undoStack.push(record);
        current.setStatus(status);
        fillTable();
        list.moveNext();
        showCurrent();
    }

    private void undo() {
        if (undoStack.isEmpty()) {
            Theme.error(this, "There is nothing to undo.");
            return;
        }
        Attendance record = undoStack.pop();
        Attendance target = list.search(record.getStudentId());
        if (target != null) {
            target.setStatus(record.getPreviousStatus());
            list.moveTo(record.getStudentId());
        }
        fillTable();
        showCurrent();
    }

    private void save() {
        if (list.size() == 0) {
            Theme.error(this, "Load the students first.");
            return;
        }
        String error = attendanceService.save(list, loadedDate);
        if (error != null) {
            Theme.error(this, error);
            return;
        }
        undoStack.clear();
        showCurrent();
        Theme.message(this, "Attendance saved for " + loadedDate + ". Students marked 'Not Marked' were skipped.");
    }
}
