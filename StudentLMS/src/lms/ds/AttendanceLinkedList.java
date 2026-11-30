package lms.ds;

import lms.model.Attendance;

public class AttendanceLinkedList {

    private static class Node {
        Attendance data;
        Node previous;
        Node next;

        Node(Attendance data) {
            this.data = data;
            this.previous = null;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private Node current;
    private int size;

    public AttendanceLinkedList() {
        head = null;
        tail = null;
        current = null;
        size = 0;
    }

    public void insertAtBeginning(Attendance record) {
        Node node = new Node(record);
        if (head == null) {
            head = node;
            tail = node;
            current = node;
        } else {
            node.next = head;
            head.previous = node;
            head = node;
        }
        size++;
    }

    public void insertAtEnd(Attendance record) {
        Node node = new Node(record);
        if (tail == null) {
            head = node;
            tail = node;
            current = node;
        } else {
            node.previous = tail;
            tail.next = node;
            tail = node;
        }
        size++;
    }

    public boolean delete(int studentId) {
        Node node = head;
        while (node != null) {
            if (node.data.getStudentId() == studentId) {
                if (node.previous != null) {
                    node.previous.next = node.next;
                } else {
                    head = node.next;
                }
                if (node.next != null) {
                    node.next.previous = node.previous;
                } else {
                    tail = node.previous;
                }
                if (current == node) {
                    current = node.next != null ? node.next : node.previous;
                }
                size--;
                return true;
            }
            node = node.next;
        }
        return false;
    }

    public Attendance search(int studentId) {
        Node node = head;
        while (node != null) {
            if (node.data.getStudentId() == studentId) {
                return node.data;
            }
            node = node.next;
        }
        return null;
    }

    public Attendance[] traverseForward() {
        Attendance[] result = new Attendance[size];
        Node node = head;
        int index = 0;
        while (node != null) {
            result[index] = node.data;
            index++;
            node = node.next;
        }
        return result;
    }

    public Attendance[] traverseBackward() {
        Attendance[] result = new Attendance[size];
        Node node = tail;
        int index = 0;
        while (node != null) {
            result[index] = node.data;
            index++;
            node = node.previous;
        }
        return result;
    }

    public Attendance getCurrent() {
        if (current == null) {
            return null;
        }
        return current.data;
    }

    public boolean moveNext() {
        if (current != null && current.next != null) {
            current = current.next;
            return true;
        }
        return false;
    }

    public boolean movePrevious() {
        if (current != null && current.previous != null) {
            current = current.previous;
            return true;
        }
        return false;
    }

    public boolean moveTo(int studentId) {
        Node node = head;
        while (node != null) {
            if (node.data.getStudentId() == studentId) {
                current = node;
                return true;
            }
            node = node.next;
        }
        return false;
    }

    public int currentPosition() {
        int position = 1;
        Node node = head;
        while (node != null) {
            if (node == current) {
                return position;
            }
            position++;
            node = node.next;
        }
        return 0;
    }

    public boolean hasNext() {
        return current != null && current.next != null;
    }

    public boolean hasPrevious() {
        return current != null && current.previous != null;
    }

    public int size() {
        return size;
    }
}
