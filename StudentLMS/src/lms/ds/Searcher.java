package lms.ds;

import lms.model.Student;

public class Searcher {

    public static boolean contains(String text, String part) {
        int textLength = text.length();
        int partLength = part.length();
        if (partLength == 0) {
            return true;
        }
        for (int start = 0; start + partLength <= textLength; start++) {
            boolean match = true;
            for (int k = 0; k < partLength; k++) {
                if (Character.toLowerCase(text.charAt(start + k)) != Character.toLowerCase(part.charAt(k))) {
                    match = false;
                    break;
                }
            }
            if (match) {
                return true;
            }
        }
        return false;
    }

    public static DynamicArray linearSearchByName(DynamicArray list, String name) {
        DynamicArray found = new DynamicArray();
        for (int i = 0; i < list.size(); i++) {
            if (contains(list.get(i).getFullName(), name)) {
                found.add(list.get(i));
            }
        }
        return found;
    }

    public static int linearSearchByRoll(DynamicArray list, String roll) {
        for (int i = 0; i < list.size(); i++) {
            if (Sorter.compareText(list.get(i).getRollNumber(), roll) == 0) {
                return i;
            }
        }
        return -1;
    }

    public static int binarySearchByRoll(DynamicArray sortedList, String roll) {
        int low = 0;
        int high = sortedList.size() - 1;
        while (low <= high) {
            int middle = (low + high) / 2;
            Student student = sortedList.get(middle);
            int result = Sorter.compareText(roll, student.getRollNumber());
            if (result == 0) {
                return middle;
            } else if (result < 0) {
                high = middle - 1;
            } else {
                low = middle + 1;
            }
        }
        return -1;
    }
}
