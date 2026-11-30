package lms.ds;

import lms.model.Student;

public class BinarySearchTree {

    private static class Node {
        Student student;
        Node left;
        Node right;

        Node(Student student) {
            this.student = student;
            this.left = null;
            this.right = null;
        }
    }

    private Node root;
    private int count;
    private boolean changed;

    public BinarySearchTree() {
        root = null;
        count = 0;
    }

    public boolean insert(Student student) {
        changed = false;
        root = insertNode(root, student);
        return changed;
    }

    private Node insertNode(Node node, Student student) {
        if (node == null) {
            changed = true;
            count++;
            return new Node(student);
        }
        int result = Sorter.compareText(student.getRollNumber(), node.student.getRollNumber());
        if (result < 0) {
            node.left = insertNode(node.left, student);
        } else if (result > 0) {
            node.right = insertNode(node.right, student);
        }
        return node;
    }

    public Student search(String rollNumber) {
        Node node = root;
        while (node != null) {
            int result = Sorter.compareText(rollNumber, node.student.getRollNumber());
            if (result == 0) {
                return node.student;
            } else if (result < 0) {
                node = node.left;
            } else {
                node = node.right;
            }
        }
        return null;
    }

    public boolean delete(String rollNumber) {
        changed = false;
        root = deleteNode(root, rollNumber);
        if (changed) {
            count--;
        }
        return changed;
    }

    private Node deleteNode(Node node, String rollNumber) {
        if (node == null) {
            return null;
        }
        int result = Sorter.compareText(rollNumber, node.student.getRollNumber());
        if (result < 0) {
            node.left = deleteNode(node.left, rollNumber);
        } else if (result > 0) {
            node.right = deleteNode(node.right, rollNumber);
        } else {
            changed = true;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node smallest = node.right;
            while (smallest.left != null) {
                smallest = smallest.left;
            }
            node.student = smallest.student;
            boolean wasChanged = changed;
            node.right = deleteNode(node.right, smallest.student.getRollNumber());
            changed = wasChanged;
        }
        return node;
    }

    public DynamicArray inorder() {
        DynamicArray result = new DynamicArray();
        inorderVisit(root, result);
        return result;
    }

    private void inorderVisit(Node node, DynamicArray result) {
        if (node == null) {
            return;
        }
        inorderVisit(node.left, result);
        result.add(node.student);
        inorderVisit(node.right, result);
    }

    public DynamicArray preorder() {
        DynamicArray result = new DynamicArray();
        preorderVisit(root, result);
        return result;
    }

    private void preorderVisit(Node node, DynamicArray result) {
        if (node == null) {
            return;
        }
        result.add(node.student);
        preorderVisit(node.left, result);
        preorderVisit(node.right, result);
    }

    public DynamicArray postorder() {
        DynamicArray result = new DynamicArray();
        postorderVisit(root, result);
        return result;
    }

    private void postorderVisit(Node node, DynamicArray result) {
        if (node == null) {
            return;
        }
        postorderVisit(node.left, result);
        postorderVisit(node.right, result);
        result.add(node.student);
    }

    public int height() {
        return heightOf(root);
    }

    private int heightOf(Node node) {
        if (node == null) {
            return 0;
        }
        int leftHeight = heightOf(node.left);
        int rightHeight = heightOf(node.right);
        if (leftHeight > rightHeight) {
            return leftHeight + 1;
        }
        return rightHeight + 1;
    }

    public int count() {
        return count;
    }
}
