package revpay.dao;

import revpay.model.User;
import revpay.util.DBConnection;

import java.sql.*;

public class UserDAO {

    // ================= CREATE USER (KEEP) =================
    public int createUser(String name, String email, String phone,
                          String passwordHash, String userType) throws Exception {

        String sql = """
            INSERT INTO users (full_name, email, phone, password_hash, user_type,
                               failed_attempts, account_locked)
            VALUES (?, ?, ?, ?, ?, 0, false)
        """;

        Connection con = DBConnection.getConnection();
        PreparedStatement ps =
                con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, phone);
        ps.setString(4, passwordHash);
        ps.setString(5, userType);

        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        if (rs.next()) {
            return rs.getInt(1);
        }

        throw new Exception("User creation failed");
    }

    // ================= FIND USER (OBJECT VERSION – NEW) =================
    public User findUserObjectByEmail(String email) throws Exception {

        String sql = "SELECT * FROM users WHERE email=?";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, email);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            User u = new User();
            u.setId(rs.getInt("id"));
            u.setEmail(rs.getString("email"));
            u.setPassword(rs.getString("password_hash"));
            u.setFailedAttempts(rs.getInt("failed_attempts"));
            u.setAccountLocked(rs.getBoolean("account_locked"));
            u.setSecurityAnswer(rs.getString("security_answer"));
            u.setTransactionPin(rs.getString("transaction_pin"));
            return u;
        }
        return null;
    }

    // ================= FIND USER (OLD – KEEP) =================
    public ResultSet findByEmail(String email) throws Exception {

        String sql = "SELECT * FROM users WHERE email = ?";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, email);
        return ps.executeQuery();
    }

    // ================= SECURITY HELPERS =================
    public void incrementAttempts(int id) throws Exception {
        update("UPDATE users SET failed_attempts = failed_attempts + 1 WHERE id=?", id);
    }

    public void resetAttempts(int id) throws Exception {
        update("UPDATE users SET failed_attempts = 0 WHERE id=?", id);
    }

    public void lockAccount(int id) throws Exception {
        update("UPDATE users SET account_locked = true WHERE id=?", id);
    }

    public void updatePassword(int id, String passwordHash) throws Exception {
        update("UPDATE users SET password_hash=? WHERE id=?", passwordHash, id);
    }

    // ================= INTERNAL UPDATE =================
    private void update(String sql, Object... args) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < args.length; i++) {
            ps.setObject(i + 1, args[i]);
        }
        ps.executeUpdate();
    }
}
