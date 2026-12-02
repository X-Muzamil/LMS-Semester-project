package lms.ds;

import lms.model.Student;

public class Sorter {

    public static final int BY_NAME = 1;
    public static final int BY_ROLL = 2;
    public static final int BY_MARKS = 3;

    public static int compareText(String a, String b) {
        int length = a.length() < b.length() ? a.length() : b.length();
        for (int i = 0; i < length; i++) {
            char x = Character.toLowerCase(a.charAt(i));
            char y = Character.toLowerCase(b.charAt(i));
            if (x != y) {
                return x < y ? -1 : 1;
            }
        }
        if (a.length() == b.length()) {
            return 0;
        }
        return a.length() < b.length() ? -1 : 1;
    }

    private static int compare(Student a, Student b, int field) {
        if (field == BY_NAME) {
            return compareText(a.getFullName(), b.getFullName());
        }
        if (field == BY_ROLL) {
            return compareText(a.getRollNumber(), b.getRollNumber());
        }
        if (a.getAverage() < b.getAverage()) {
            return -1;
        }
        if (a.getAverage() > b.getAverage()) {
            return 1;
        }
        return 0;
    }

    private static boolean comesBefore(Student a, Student b, int field, boolean ascending) {
        int result = compare(a, b, field);
        if (ascending) {
            return result < 0;
        }
        return result > 0;
    }

    private static void swap(DynamicArray list, int i, int j) {
        Student temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }

    public static void bubbleSort(DynamicArray list, int field, boolean ascending) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (comesBefore(list.get(j + 1), list.get(j), field, ascending)) {
                    swap(list, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    public static void selectionSort(DynamicArray list, int field, boolean ascending) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            int best = i;
            for (int j = i + 1; j < n; j++) {
                if (comesBefore(list.get(j), list.get(best), field, ascending)) {
                    best = j;
                }
            }
            if (best != i) {
                swap(list, i, best);
            }
        }
    }

    public static DynamicArray selectionSortTop(DynamicArray list, int count, int field, boolean ascending) {
        DynamicArray work = list.copy();
        int n = work.size();
        int passes = count < n ? count : n;
        DynamicArray result = new DynamicArray();
        for (int i = 0; i < passes; i++) {
            int best = i;
            for (int j = i + 1; j < n; j++) {
                if (comesBefore(work.get(j), work.get(best), field, ascending)) {
                    best = j;
                }
            }
            if (best != i) {
                swap(work, i, best);
            }
            result.add(work.get(i));
        }
        return result;
    }

    public static void insertionSort(DynamicArray list, int field, boolean ascending) {
        int n = list.size();
        for (int i = 1; i < n; i++) {
            Student key = list.get(i);
            int j = i - 1;
            while (j >= 0 && comesBefore(key, list.get(j), field, ascending)) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }

    public static void mergeSort(DynamicArray list, int field, boolean ascending) {
        int n = list.size();
        if (n < 2) {
            return;
        }
        Student[] items = list.toArray();
        Student[] helper = new Student[n];
        mergeSortRange(items, helper, 0, n - 1, field, ascending);
        for (int i = 0; i < n; i++) {
            list.set(i, items[i]);
        }
    }

    private static void mergeSortRange(Student[] items, Student[] helper, int low, int high, int field, boolean ascending) {
        if (low >= high) {
            return;
        }
        int middle = (low + high) / 2;
        mergeSortRange(items, helper, low, middle, field, ascending);
        mergeSortRange(items, helper, middle + 1, high, field, ascending);
        int left = low;
        int right = middle + 1;
        int position = low;
        while (left <= middle && right <= high) {
            if (comesBefore(items[right], items[left], field, ascending)) {
                helper[position] = items[right];
                right++;
            } else {
                helper[position] = items[left];
                left++;
            }
            position++;
        }
        while (left <= middle) {
            helper[position] = items[left];
            left++;
            position++;
        }
        while (right <= high) {
            helper[position] = items[right];
            right++;
            position++;
        }
        for (int i = low; i <= high; i++) {
            items[i] = helper[i];
        }
    }

    public static void sort(DynamicArray list, int algorithm, int field, boolean ascending) {
        if (algorithm == 0) {
            bubbleSort(list, field, ascending);
        } else if (algorithm == 1) {
            selectionSort(list, field, ascending);
        } else if (algorithm == 2) {
            insertionSort(list, field, ascending);
        } else {
            mergeSort(list, field, ascending);
        }
    }
}
