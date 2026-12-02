package lms.ds;

import lms.model.Student;

public class DynamicArray {

    private Student[] data;
    private int size;

    public DynamicArray() {
        data = new Student[4];
        size = 0;
    }

    public void add(Student student) {
        if (size == data.length) {
            resize();
        }
        data[size] = student;
        size++;
    }

    public Student get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return data[index];
    }

    public void set(int index, Student student) {
        if (index >= 0 && index < size) {
            data[index] = student;
        }
    }

    public Student remove(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        Student removed = data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[size - 1] = null;
        size--;
        return removed;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void resize() {
        Student[] bigger = new Student[data.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = data[i];
        }
        data = bigger;
    }

    public Student[] toArray() {
        Student[] result = new Student[size];
        for (int i = 0; i < size; i++) {
            result[i] = data[i];
        }
        return result;
    }

    public DynamicArray copy() {
        DynamicArray result = new DynamicArray();
        for (int i = 0; i < size; i++) {
            result.add(data[i]);
        }
        return result;
    }
}
