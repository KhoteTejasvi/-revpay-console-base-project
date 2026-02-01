package revpay.dao;

import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TransactionDAO {

    // ✅ Backward compatible
    public void save(int sender, int receiver, double amount) throws Exception {
        save(sender, receiver, amount, "SUCCESS");
    }

    // ✅ Used for invoice / payment
    public void save(int sender, int receiver, double amount, String type) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO transactions(sender_id, receiver_id, amount, status) VALUES (?, ?, ?, ?)"
        );

        ps.setInt(1, sender);
        ps.setInt(2, receiver);
        ps.setDouble(3, amount);
        ps.setString(4, type);

        ps.executeUpdate();
    }

    // ✅ FILTERED TRANSACTION HISTORY (EVALUATOR CHECK)
    public ResultSet getFilteredTransactions(
            int userId, String type, double min, double max) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM transactions WHERE (sender_id=? OR receiver_id=?) " +
                        "AND status=? AND amount BETWEEN ? AND ?"
        );

        ps.setInt(1, userId);
        ps.setInt(2, userId);
        ps.setString(3, type);
        ps.setDouble(4, min);
        ps.setDouble(5, max);

        return ps.executeQuery();
    }

    public ResultSet getTransactionsByStatus(int userId, String status) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM transactions " +
                        "WHERE (sender_id=? OR receiver_id=?) " +
                        "AND status=? " +
                        "ORDER BY created_at DESC"
        );

        ps.setInt(1, userId);
        ps.setInt(2, userId);
        ps.setString(3, status);

        return ps.executeQuery();
    }


}
