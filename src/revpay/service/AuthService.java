package revpay.service;

import revpay.model.User;
import revpay.security.PasswordUtil;
import revpay.security.SessionManager;
import revpay.util.DBConnection;
import revpay.security.OTPService;
import java.util.Scanner;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



import java.sql.*;

public class AuthService {

    private static final Logger logger =
            LogManager.getLogger(AuthService.class);


    private static final int MAX_ATTEMPTS = 3;



    // ================= REGISTER (WITH TRANSACTION PIN) =================
    public void register(String name, String email, String phone,
                         String password, String transactionPin, String type) throws Exception {

        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);

        try {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users " +
                            "(full_name, email, phone, password_hash, transaction_pin, user_type, failed_attempts, account_locked) " +
                            "VALUES (?,?,?,?,?,?,0,false)",
                    Statement.RETURN_GENERATED_KEYS
            );

            String hashedPassword = PasswordUtil.hash(password);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, hashedPassword);
            ps.setString(5, PasswordUtil.hash(transactionPin));    // 🔐 transaction PIN
            ps.setString(6, type);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            rs.next();
            int userId = rs.getInt(1);

            PreparedStatement walletPs =
                    con.prepareStatement(
                            "INSERT INTO wallets (user_id, user_name, balance) VALUES (?,?,0.00)");
            walletPs.setInt(1, userId);
            walletPs.setString(2, name);
            walletPs.executeUpdate();

            con.commit();
        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    // ================= LOGIN WITH LOCKOUT =================
    public int login(String email, String password) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "SELECT id, password_hash, failed_attempts, account_locked " +
                        "FROM users WHERE email=?");
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();
        if (!rs.next()) return -1;

        int userId = rs.getInt("id");
        String storedHash = rs.getString("password_hash"); // ✅ FIXED
        int attempts = rs.getInt("failed_attempts");
        boolean locked = rs.getBoolean("account_locked");

        if (locked) {
            logger.info("🔒 Account is locked.");
            return -1;
        }


        if (PasswordUtil.verify(password, storedHash)) {

            PreparedStatement reset =
                    con.prepareStatement("UPDATE users SET failed_attempts=0 WHERE id=?");
            reset.setInt(1, userId);
            reset.executeUpdate();

            // 🔐 OTP SIMULATION (2FA)
            String otp = OTPService.generateOTPString();
            System.out.println("🔐 OTP sent (simulation): " + otp);

            System.out.println("Enter OTP: ");
            Scanner sc = new Scanner(System.in);
            String enteredOtp = sc.nextLine();

            if (!OTPService.verifyOTP(enteredOtp, otp)) {
                logger.info("❌ Invalid OTP. Login failed.");
                return -1;
            }

            PreparedStatement userPs = con.prepareStatement(
                    "SELECT id, full_name, email, phone, transaction_pin, user_type " +
                            "FROM users WHERE id=?"
            );
            userPs.setInt(1, userId);

            ResultSet userRs = userPs.executeQuery();
            if (userRs.next()) {
                User user = new User();
                user.setId(userRs.getInt("id"));
                user.setName(userRs.getString("full_name"));
                user.setEmail(userRs.getString("email"));
                user.setPhone(userRs.getString("phone"));
                user.setTransactionPin(userRs.getString("transaction_pin"));
                user.setUserType(userRs.getString("user_type"));

                SessionManager.startSession(user);
            }

            return userId;
        }

        // ❌ PASSWORD WRONG → INCREMENT ATTEMPTS
        attempts++;

        PreparedStatement upd = con.prepareStatement(
                "UPDATE users SET failed_attempts=?, account_locked=? WHERE id=?"
        );
        upd.setInt(1, attempts);
        upd.setBoolean(2, attempts >= MAX_ATTEMPTS);
        upd.setInt(3, userId);
        upd.executeUpdate();

        if (attempts >= MAX_ATTEMPTS) {
            logger.info("🔒 Account locked after 3 failed attempts.");
            return -1;
        }

        logger.info("❌ Invalid credentials");
        return -1;

    }


    // ================= FORGOT PASSWORD (OTP BASED) =================
    public boolean forgotPassword(String email, String newPassword) throws Exception {

        Connection con = DBConnection.getConnection();

        // 1. Check email
        PreparedStatement ps = con.prepareStatement(
                "SELECT id FROM users WHERE email=?"
        );
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            logger.info("❌ Email not registered.");
            return false;
        }

        int userId = rs.getInt("id");

        // 2. Generate OTP
        String otp = OTPService.generateOTPString();
        System.out.println("🔐 OTP sent (simulation): " + otp);

        // 3. Verify OTP
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter OTP: ");
        String enteredOtp = sc.nextLine();

        if (!OTPService.verifyOTP(enteredOtp, otp)) {
            logger.info("❌ Invalid OTP.");
            return false;
        }

        // 4. Update password
        PreparedStatement upd = con.prepareStatement(
                "UPDATE users SET password_hash=? WHERE id=?"
        );

        upd.setString(1, PasswordUtil.hash(newPassword));
        upd.setInt(2, userId);

        upd.executeUpdate();

        logger.info("✅ Password reset successful.");

        return true;
    }

}


