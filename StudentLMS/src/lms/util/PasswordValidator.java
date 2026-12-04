package lms.util;

public class PasswordValidator {

    public static String validate(String password, String confirm) {
        if (password == null || password.length() == 0) {
            return "Password is required.";
        }
        if (password.length() < 8) {
            return "Password must have at least 8 characters.";
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (c == ' ' || c == '\t') {
                return "Password must not contain spaces.";
            }
            if (InputValidator.isLetter(c)) {
                hasLetter = true;
            } else if (InputValidator.isDigit(c)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }
        if (!hasLetter) {
            return "Password must contain at least one English letter.";
        }
        if (!hasDigit) {
            return "Password must contain at least one number.";
        }
        if (!hasSpecial) {
            return "Password must contain at least one special character.";
        }
        if (confirm != null && !password.equals(confirm)) {
            return "Password and confirm password do not match.";
        }
        return null;
    }
}
