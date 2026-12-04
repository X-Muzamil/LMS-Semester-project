package lms.util;

import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordHasher {

    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;
    private static final String HEX = "0123456789abcdef";

    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return toHex(salt);
    }

    public static String hash(String password, String saltHex) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), fromHex(saltHex), ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashBytes = factory.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return toHex(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Password hashing failed: " + e.getMessage());
        }
    }

    public static boolean verify(String password, String saltHex, String expectedHash) {
        String actual = hash(password, saltHex);
        if (actual.length() != expectedHash.length()) {
            return false;
        }
        int difference = 0;
        for (int i = 0; i < actual.length(); i++) {
            difference = difference | (actual.charAt(i) ^ expectedHash.charAt(i));
        }
        return difference == 0;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xff;
            builder.append(HEX.charAt(value / 16));
            builder.append(HEX.charAt(value % 16));
        }
        return builder.toString();
    }

    private static byte[] fromHex(String text) {
        byte[] bytes = new byte[text.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            int high = HEX.indexOf(text.charAt(i * 2));
            int low = HEX.indexOf(text.charAt(i * 2 + 1));
            bytes[i] = (byte) (high * 16 + low);
        }
        return bytes;
    }
}
