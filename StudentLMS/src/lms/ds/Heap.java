package lms.ds;

import lms.model.Student;

public class Heap {

    private Student[] items;
    private int size;

    public Heap() {
        items = new Student[16];
        size = 0;
    }

    public void insert(Student student) {
        if (size == items.length) {
            Student[] bigger = new Student[items.length * 2];
            for (int i = 0; i < size; i++) {
                bigger[i] = items[i];
            }
            items = bigger;
        }
        items[size] = student;
        moveUp(size);
        size++;
    }

    public Student extractMax() {
        if (size == 0) {
            return null;
        }
        Student max = items[0];
        size--;
        items[0] = items[size];
        items[size] = null;
        if (size > 0) {
            moveDown(0);
        }
        return max;
    }

    public Student peek() {
        if (size == 0) {
            return null;
        }
        return items[0];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private boolean isBigger(Student a, Student b) {
        if (a.getAverage() != b.getAverage()) {
            return a.getAverage() > b.getAverage();
        }
        return Sorter.compareText(a.getFullName(), b.getFullName()) < 0;
    }

    private void swap(int i, int j) {
        Student temp = items[i];
        items[i] = items[j];
        items[j] = temp;
    }

    private void moveUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (isBigger(items[index], items[parent])) {
                swap(index, parent);
                index = parent;
            } else {
                break;
            }
        }
    }

    private void moveDown(int index) {
        while (true) {
            int left = index * 2 + 1;
            int right = index * 2 + 2;
            int largest = index;
            if (left < size && isBigger(items[left], items[largest])) {
                largest = left;
            }
            if (right < size && isBigger(items[right], items[largest])) {
                largest = right;
            }
            if (largest == index) {
                break;
            }
            swap(index, largest);
            index = largest;
        }
    }
}
