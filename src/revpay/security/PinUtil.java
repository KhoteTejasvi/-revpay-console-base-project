package revpay.security;

public class PinUtil {

    public static boolean verifyPin(String inputPin, String storedHash) {
        if (storedHash == null) return false;
        return PasswordUtil.verify(inputPin, storedHash);
    }
}
