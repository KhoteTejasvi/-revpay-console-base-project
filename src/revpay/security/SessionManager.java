package revpay.security;

import revpay.model.User;

public class SessionManager {

    private static User currentUser;
    private static long loginTime;

    // 15 minutes timeout
    private static final long SESSION_TIMEOUT = 15 * 60 * 1000; // 5 minutes

    // Start session
    public static void startSession(User user) {
        currentUser = user;
        loginTime = System.currentTimeMillis();
    }

    // NEW METHOD (from image)
    public static boolean isSessionExpired() {

        if (currentUser == null) {
            return true;
        }

        if (System.currentTimeMillis() - loginTime > SESSION_TIMEOUT) {
            System.out.println("⏰ Session expired. Please login again.");
            logout();
            return true;
        }

        return false;
    }

    //  Updated to use isSessionExpired()
    public static User getCurrentUser() {
        if (isSessionExpired()) {
            return null;
        }
        return currentUser;
    }

    //  Logout
    public static void logout() {
        currentUser = null;
        loginTime = 0;
        System.out.println("🔒 Logged out successfully.");
    }
}

