package lms.util;

public class EmailValidator {

    public static final String DOMAIN = "@gmail.com";

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String text = input.trim();
        boolean hasAt = false;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == '@') {
                hasAt = true;
            }
        }
        if (!hasAt && text.length() > 0) {
            text = text + DOMAIN;
        }
        return text.toLowerCase();
    }

    public static String validate(String email) {
        if (email == null || email.length() == 0) {
            return "Email is required.";
        }
        if (InputValidator.hasSpace(email)) {
            return "Email must not contain spaces.";
        }
        int atCount = 0;
        for (int i = 0; i < email.length(); i++) {
            if (email.charAt(i) == '@') {
                atCount++;
            }
        }
        if (atCount != 1) {
            return "Email must contain exactly one @ symbol.";
        }
        if (!email.endsWith(DOMAIN)) {
            return "Only Gmail addresses are allowed (example: ali123@gmail.com).";
        }
        String username = email.substring(0, email.length() - DOMAIN.length());
        if (username.length() == 0) {
            return "Email username is required.";
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < username.length(); i++) {
            char c = username.charAt(i);
            if (InputValidator.isLetter(c)) {
                hasLetter = true;
            } else if (InputValidator.isDigit(c)) {
                hasDigit = true;
            } else if (c != '.') {
                return "Email username may contain only letters, digits and dots.";
            }
        }
        if (username.charAt(0) == '.' || username.charAt(username.length() - 1) == '.') {
            return "Email username must not start or end with a dot.";
        }
        if (!hasLetter || !hasDigit) {
            return "Email username must contain at least one letter and one digit.";
        }
        return null;
    }
}
