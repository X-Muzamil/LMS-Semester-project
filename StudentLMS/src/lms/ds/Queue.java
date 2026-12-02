package lms.ds;

import lms.model.Student;

public class Queue {

    private static class Node {
        Student data;
        Node next;

        Node(Student data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public Queue() {
        front = null;
        rear = null;
        size = 0;
    }

    public void enqueue(Student student) {
        Node node = new Node(student);
        if (rear == null) {
            front = node;
            rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    public Student dequeue() {
        if (front == null) {
            return null;
        }
        Student student = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return student;
    }

    public Student peek() {
        if (front == null) {
            return null;
        }
        return front.data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}
