package lms.ui;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import lms.ds.BinarySearchTree;
import lms.ds.DynamicArray;
import lms.ds.Searcher;
import lms.ds.Sorter;
import lms.model.Student;
import lms.service.ReportService;
import lms.service.StudentService;
import lms.ui.components.Theme;

public class StudentManagementPanel extends JPanel {

    private StudentService studentService = new StudentService();
    private ReportService reportService = new ReportService();
    private DynamicArray allStudents = new DynamicArray();
    private DynamicArray displayed = new DynamicArray();

    private DefaultTableModel model = Theme.readOnlyModel(
            new String[]{"ID", "Full Name", "Email", "Roll No", "Department", "Semester", "Section", "Avg %"});
    private JTable table = new JTable(model);
    private JTextField searchField = Theme.field(16);
    private JComboBox<String> searchBy = new JComboBox<String>(
            new String[]{"Name (Linear Search)", "Roll No (Binary Search)", "Student ID (Hash Table)"});
    private JComboBox<String> sortBy = new JComboBox<String>(new String[]{"Name", "Roll Number", "Marks"});
    private JComboBox<String> algorithm = new JComboBox<String>(
            new String[]{"Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort"});
    private JComboBox<String> order = new JComboBox<String>(new String[]{"Ascending", "Descending"});
    private JComboBox<String> traversal = new JComboBox<String>(
            new String[]{"Inorder (sorted)", "Preorder", "Postorder"});
    private JLabel infoLabel = Theme.muted(" ");

    public StudentManagementPanel() {
        setLayout(new BorderLayout());
        JPanel page = Theme.pagePanel();
        add(page, BorderLayout.CENTER);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.title("Manage Students"), BorderLayout.NORTH);
        JPanel tools = new JPanel(new java.awt.GridLayout(3, 1));
        tools.setOpaque(false);

        JPanel searchRow = Theme.toolbar();
        searchRow.add(new JLabel("Search:"));
        searchRow.add(searchField);
        searchRow.add(searchBy);
        JButton searchButton = Theme.button("Search", Theme.ACCENT);
        searchButton.addActionListener(e -> search());
        JButton showAll = Theme.button("Show All", Theme.MUTED);
        showAll.addActionListener(e -> refresh());
        searchRow.add(searchButton);
        searchRow.add(showAll);

        JPanel sortRow = Theme.toolbar();
        sortRow.add(new JLabel("Sort by:"));
        sortRow.add(sortBy);
        sortRow.add(algorithm);
        sortRow.add(order);
        JButton sortButton = Theme.button("Sort", Theme.ACCENT);
        sortButton.addActionListener(e -> sort());
        sortRow.add(sortButton);

        JPanel bstRow = Theme.toolbar();
        bstRow.add(new JLabel("BST by Roll No:"));
        bstRow.add(traversal);
        JButton bstButton = Theme.button("Show BST Traversal", Theme.PRIMARY);
        bstButton.addActionListener(e -> showTree());
        bstRow.add(bstButton);

        tools.add(searchRow);
        tools.add(sortRow);
        tools.add(bstRow);
        top.add(tools, BorderLayout.CENTER);
        top.add(infoLabel, BorderLayout.SOUTH);

        Theme.styleTable(table);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JPanel buttons = Theme.toolbar();
        JButton add = Theme.button("Add Student", Theme.SUCCESS);
        add.addActionListener(e -> addStudent());
        JButton edit = Theme.button("Edit Student", Theme.WARNING);
        edit.addActionListener(e -> editStudent());
        JButton delete = Theme.button("Delete Student", Theme.DANGER);
        delete.addActionListener(e -> deleteStudent());
        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);

        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(buttons, BorderLayout.SOUTH);
    }

    public void refresh() {
        allStudents = studentService.getAllStudents();
        reportService.loadAverages(allStudents);
        displayed = allStudents.copy();
        fillTable("Showing all students: " + displayed.size());
    }

    private void fillTable(String message) {
        model.setRowCount(0);
        for (int i = 0; i < displayed.size(); i++) {
            Student s = displayed.get(i);
            String average = s.isHasMarks() ? lms.util.GradeCalculator.format(s.getAverage()) : "-";
            model.addRow(new Object[]{s.getId(), s.getFullName(), s.getEmail(), s.getRollNumber(),
                    s.getDepartment(), s.getSemester(), s.getSection(), average});
        }
        infoLabel.setText(message);
    }

    private void search() {
        String text = searchField.getText().trim();
        if (text.length() == 0) {
            Theme.error(this, "Please type something to search.");
            return;
        }
        int type = searchBy.getSelectedIndex();
        if (type == 0) {
            displayed = Searcher.linearSearchByName(allStudents, text);
            fillTable("Linear search found " + displayed.size() + " student(s) for name containing '" + text + "'.");
        } else if (type == 1) {
            DynamicArray sorted = allStudents.copy();
            Sorter.mergeSort(sorted, Sorter.BY_ROLL, true);
            int index = Searcher.binarySearchByRoll(sorted, text);
            displayed = new DynamicArray();
            if (index >= 0) {
                displayed.add(sorted.get(index));
            }
            fillTable("Binary search on roll numbers (sorted first with Merge Sort): "
                    + (index >= 0 ? "found." : "not found."));
        } else {
            if (!lms.util.InputValidator.isNumber(text) || text.indexOf('.') >= 0) {
                Theme.error(this, "Student ID must be a whole number.");
                return;
            }
            Student s = studentService.findById(Integer.parseInt(text));
            displayed = new DynamicArray();
            if (s != null) {
                Student fromList = null;
                for (int i = 0; i < allStudents.size(); i++) {
                    if (allStudents.get(i).getId() == s.getId()) {
                        fromList = allStudents.get(i);
                    }
                }
                displayed.add(fromList != null ? fromList : s);
            }
            fillTable("Hash table lookup by student ID: " + (s != null ? "found." : "not found."));
        }
    }

    private void sort() {
        int field = Sorter.BY_NAME;
        if (sortBy.getSelectedIndex() == 1) {
            field = Sorter.BY_ROLL;
        } else if (sortBy.getSelectedIndex() == 2) {
            field = Sorter.BY_MARKS;
        }
        boolean ascending = order.getSelectedIndex() == 0;
        Sorter.sort(displayed, algorithm.getSelectedIndex(), field, ascending);
        fillTable("Sorted by " + sortBy.getSelectedItem() + " using " + algorithm.getSelectedItem()
                + " (" + order.getSelectedItem() + ").");
    }

    private void showTree() {
        BinarySearchTree tree = new BinarySearchTree();
        for (int i = 0; i < allStudents.size(); i++) {
            tree.insert(allStudents.get(i));
        }
        int type = traversal.getSelectedIndex();
        if (type == 0) {
            displayed = tree.inorder();
        } else if (type == 1) {
            displayed = tree.preorder();
        } else {
            displayed = tree.postorder();
        }
        fillTable("BST " + traversal.getSelectedItem() + " | Nodes: " + tree.count() + " | Height: " + tree.height());
    }

    private Student selectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Theme.error(this, "Please select a student from the table first.");
            return null;
        }
        int id = (Integer) model.getValueAt(row, 0);
        return studentService.findById(id);
    }

    private void addStudent() {
        JTextField name = Theme.field(20);
        JTextField email = Theme.field(20);
        JPasswordField password = Theme.passwordField(20);
        JPasswordField confirm = Theme.passwordField(20);
        JTextField roll = Theme.field(20);
        JTextField department = Theme.field(20);
        JComboBox<String> semester = new JComboBox<String>(new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
        JTextField section = Theme.field(20);
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Full Name", name);
        Theme.addRow(form, 1, "Email", email);
        Theme.addRow(form, 2, "Password", Theme.passwordRow(password));
        Theme.addRow(form, 3, "Confirm Password", Theme.passwordRow(confirm));
        Theme.addRow(form, 4, "Roll Number", roll);
        Theme.addRow(form, 5, "Department", department);
        Theme.addRow(form, 6, "Semester", semester);
        Theme.addRow(form, 7, "Section", section);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Add Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            String error = studentService.addStudent(name.getText(), email.getText(),
                    new String(password.getPassword()), new String(confirm.getPassword()),
                    roll.getText(), department.getText(), Integer.parseInt((String) semester.getSelectedItem()),
                    section.getText());
            if (error == null) {
                refresh();
                return;
            }
            Theme.error(this, error);
        }
    }

    private void editStudent() {
        Student student = selectedStudent();
        if (student == null) {
            return;
        }
        JTextField name = Theme.field(20);
        name.setText(student.getFullName());
        JTextField email = Theme.field(20);
        email.setText(student.getEmail());
        email.setEditable(false);
        JTextField roll = Theme.field(20);
        roll.setText(student.getRollNumber());
        JTextField department = Theme.field(20);
        department.setText(student.getDepartment());
        JComboBox<String> semester = new JComboBox<String>(new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
        semester.setSelectedItem("" + student.getSemester());
        JTextField section = Theme.field(20);
        section.setText(student.getSection());
        JPanel form = Theme.formPanel();
        Theme.addRow(form, 0, "Full Name", name);
        Theme.addRow(form, 1, "Email", email);
        Theme.addRow(form, 2, "Roll Number", roll);
        Theme.addRow(form, 3, "Department", department);
        Theme.addRow(form, 4, "Semester", semester);
        Theme.addRow(form, 5, "Section", section);
        while (true) {
            int answer = JOptionPane.showConfirmDialog(this, form, "Edit Student", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (answer != JOptionPane.OK_OPTION) {
                return;
            }
            String error = studentService.updateStudent(student.getId(), name.getText(), roll.getText(),
                    department.getText(), Integer.parseInt((String) semester.getSelectedItem()), section.getText());
            if (error == null) {
                refresh();
                return;
            }
            Theme.error(this, error);
        }
    }

    private void deleteStudent() {
        Student student = selectedStudent();
        if (student == null) {
            return;
        }
        if (Theme.confirm(this, "Delete " + student.getFullName() + " and all of their records?")) {
            String error = studentService.deleteStudent(student.getId());
            if (error != null) {
                Theme.error(this, error);
            }
            refresh();
        }
    }
}
