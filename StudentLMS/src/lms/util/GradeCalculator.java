package lms.util;

import lms.model.Marks;

public class GradeCalculator {

    public static final double MAX_ASSIGNMENT = 10;
    public static final double MAX_QUIZ = 10;
    public static final double MAX_MIDTERM = 30;
    public static final double MAX_FINAL = 50;
    public static final double MAX_TOTAL = 100;

    public static double total(Marks m) {
        return m.getAssignment() + m.getQuiz() + m.getMidterm() + m.getFinalExam();
    }

    public static double percentage(Marks m) {
        return total(m) * 100.0 / MAX_TOTAL;
    }

    public static String grade(double percentage) {
        if (percentage >= 90) {
            return "A+";
        } else if (percentage >= 85) {
            return "A";
        } else if (percentage >= 80) {
            return "A-";
        } else if (percentage >= 75) {
            return "B+";
        } else if (percentage >= 70) {
            return "B";
        } else if (percentage >= 65) {
            return "B-";
        } else if (percentage >= 60) {
            return "C+";
        } else if (percentage >= 55) {
            return "C";
        } else if (percentage >= 50) {
            return "D";
        }
        return "F";
    }

    public static double gradePoint(double percentage) {
        if (percentage >= 85) {
            return 4.0;
        } else if (percentage >= 80) {
            return 3.7;
        } else if (percentage >= 75) {
            return 3.3;
        } else if (percentage >= 70) {
            return 3.0;
        } else if (percentage >= 65) {
            return 2.7;
        } else if (percentage >= 60) {
            return 2.3;
        } else if (percentage >= 55) {
            return 2.0;
        } else if (percentage >= 50) {
            return 1.0;
        }
        return 0.0;
    }

    public static double gpa(Marks[] list) {
        double points = 0;
        int credits = 0;
        for (int i = 0; i < list.length; i++) {
            if (list[i].isEntered()) {
                points = points + gradePoint(percentage(list[i])) * list[i].getCreditHours();
                credits = credits + list[i].getCreditHours();
            }
        }
        if (credits == 0) {
            return 0;
        }
        return points / credits;
    }

    public static double averagePercentage(Marks[] list) {
        double sum = 0;
        int count = 0;
        for (int i = 0; i < list.length; i++) {
            if (list[i].isEntered()) {
                sum = sum + percentage(list[i]);
                count++;
            }
        }
        if (count == 0) {
            return 0;
        }
        return sum / count;
    }

    public static String format(double value) {
        long rounded = Math.round(value * 100);
        long whole = rounded / 100;
        long fraction = rounded % 100;
        String fractionText = fraction < 10 ? "0" + fraction : "" + fraction;
        return whole + "." + fractionText;
    }
}
