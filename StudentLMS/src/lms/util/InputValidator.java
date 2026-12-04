package lms.util;

public class InputValidator {

    public static boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }

    public static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    public static boolean isBlank(String text) {
        if (text == null) {
            return true;
        }
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) != ' ' && text.charAt(i) != '\t') {
                return false;
            }
        }
        return true;
    }

    public static boolean hasSpace(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ' || c == '\t' || c == '\n') {
                return true;
            }
        }
        return false;
    }

    public static String validateName(String name) {
        if (isBlank(name)) {
            return "Full name is required.";
        }
        String text = name.trim();
        if (text.length() < 3) {
            return "Full name must have at least 3 characters.";
        }
        if (text.length() > 60) {
            return "Full name must not be longer than 60 characters.";
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!isLetter(c) && c != ' ' && c != '.' && c != '\'') {
                return "Full name may contain only letters and spaces.";
            }
        }
        return null;
    }

    public static String validateRoll(String roll) {
        if (isBlank(roll)) {
            return "Roll number is required.";
        }
        String text = roll.trim();
        if (hasSpace(text)) {
            return "Roll number must not contain spaces.";
        }
        if (text.length() > 30) {
            return "Roll number is too long.";
        }
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!isLetter(c) && !isDigit(c) && c != '-' && c != '/') {
                return "Roll number may contain only letters, digits, - and /.";
            }
        }
        return null;
    }

    public static String validateText(String value, String label) {
        if (isBlank(value)) {
            return label + " is required.";
        }
        if (value.trim().length() > 80) {
            return label + " is too long.";
        }
        return null;
    }

    public static String validateSemester(int semester) {
        if (semester < 1 || semester > 8) {
            return "Semester must be between 1 and 8.";
        }
        return null;
    }

    public static String validateDate(String date) {
        if (date == null || date.length() != 10) {
            return "Date must be written as yyyy-mm-dd.";
        }
        for (int i = 0; i < 10; i++) {
            char c = date.charAt(i);
            if (i == 4 || i == 7) {
                if (c != '-') {
                    return "Date must be written as yyyy-mm-dd.";
                }
            } else if (!isDigit(c)) {
                return "Date must be written as yyyy-mm-dd.";
            }
        }
        int year = Integer.parseInt(date.substring(0, 4));
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8, 10));
        if (year < 2000 || year > 2100 || month < 1 || month > 12 || day < 1) {
            return "This date is not valid.";
        }
        int[] days = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        boolean leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0;
        int maxDay = days[month - 1];
        if (month == 2 && leap) {
            maxDay = 29;
        }
        if (day > maxDay) {
            return "This date is not valid.";
        }
        return null;
    }

    public static boolean isNumber(String text) {
        if (text == null || text.length() == 0) {
            return false;
        }
        int dots = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '.') {
                dots++;
                if (dots > 1) {
                    return false;
                }
            } else if (!isDigit(c)) {
                return false;
            }
        }
        return text.length() > dots;
    }
}
