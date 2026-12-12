import java.security.MessageDigest;

public class PasswordUtil {
    // A small helper to avoid storing plain-text passwords in the database.
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes("UTF-8"));
            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {
                result.append(String.format("%02x", b));
            }

            return result.toString();
        } catch (Exception e) {
            throw new RuntimeException("Could not process password.", e);
        }
    }
}
