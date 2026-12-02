package lms.ds;

import lms.model.Student;

public class StudentLinkedList {

    private static class Node {
        Student data;
        Node next;

        Node(Student data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public StudentLinkedList() {
        head = null;
        size = 0;
    }

    public void insertAtBeginning(Student student) {
        Node node = new Node(student);
        node.next = head;
        head = node;
        size++;
    }

    public void insertAtEnd(Student student) {
        Node node = new Node(student);
        if (head == null) {
            head = node;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = node;
        }
        size++;
    }

    public boolean delete(int studentId) {
        if (head == null) {
            return false;
        }
        if (head.data.getId() == studentId) {
            head = head.next;
            size--;
            return true;
        }
        Node current = head;
        while (current.next != null) {
            if (current.next.data.getId() == studentId) {
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public Student search(int studentId) {
        Node current = head;
        while (current != null) {
            if (current.data.getId() == studentId) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    public DynamicArray traverse() {
        DynamicArray result = new DynamicArray();
        Node current = head;
        while (current != null) {
            result.add(current.data);
            current = current.next;
        }
        return result;
    }

    public int size() {
        return size;
    }
}
