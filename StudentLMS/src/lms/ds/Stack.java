package lms.ds;

import lms.model.Attendance;

public class Stack {

    private Attendance[] items;
    private int top;

    public Stack() {
        items = new Attendance[8];
        top = 0;
    }

    public void push(Attendance item) {
        if (top == items.length) {
            Attendance[] bigger = new Attendance[items.length * 2];
            for (int i = 0; i < top; i++) {
                bigger[i] = items[i];
            }
            items = bigger;
        }
        items[top] = item;
        top++;
    }

    public Attendance pop() {
        if (top == 0) {
            return null;
        }
        top--;
        Attendance item = items[top];
        items[top] = null;
        return item;
    }

    public Attendance peek() {
        if (top == 0) {
            return null;
        }
        return items[top - 1];
    }

    public boolean isEmpty() {
        return top == 0;
    }

    public int size() {
        return top;
    }

    public void clear() {
        while (top > 0) {
            top--;
            items[top] = null;
        }
    }
}
