package revpay.dao;

import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class WalletDAO {

    // ================= OLD METHOD (BACKWARD COMPATIBLE) =================
    public static void createWalletIfNotExists(int userId) throws Exception {
        String userName = getUserNameById(userId);
        createWalletIfNotExists(userId, userName);
    }

    // ================= NEW METHOD (DB DESIGN COMPATIBLE) =================
    public static void createWalletIfNotExists(int userId, String userName) throws Exception {

        Connection con = DBConnection.getConnection();

        String checkSql = "SELECT user_id FROM wallets WHERE user_id = ?";
        PreparedStatement checkPs = con.prepareStatement(checkSql);
        checkPs.setInt(1, userId);

        ResultSet rs = checkPs.executeQuery();
        if (rs.next()) {
            return; // Wallet already exists
        }

        String insertSql =
                "INSERT INTO wallets (user_id, user_name, balance) VALUES (?, ?, 0.00)";
        PreparedStatement insertPs = con.prepareStatement(insertSql);
        insertPs.setInt(1, userId);
        insertPs.setString(2, userName);
        insertPs.executeUpdate();
    }

    // ================= REQUIRED BY TransactionService & WalletService =================
    public static void updateBalance(int userId, double amount) throws Exception {

        Connection con = DBConnection.getConnection();

        String sql =
                "UPDATE wallets SET balance = balance + ? WHERE user_id = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setDouble(1, amount);
        ps.setInt(2, userId);

        ps.executeUpdate();
    }

    // ================= HELPER =================
    private static String getUserNameById(int userId) throws Exception {

        String sql = "SELECT full_name FROM users WHERE id = ?";
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, userId);

        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString("full_name") : "Unknown User";
    }
}
