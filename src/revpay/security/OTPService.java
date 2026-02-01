package revpay.security;

import java.util.Random;

public class OTPService {

    // Backward compatible (old code will still work)
    public static int generateOTP() {
        return 100000 + new Random().nextInt(900000);
    }

    // New helper (string-based OTP)
    public static String generateOTPString() {
        return String.valueOf(generateOTP());
    }

    // OTP verification
    public static boolean verifyOTP(String input, String actual) {
        return input != null && input.equals(actual);
    }
}
