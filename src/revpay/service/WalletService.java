package revpay.service;

import revpay.util.DBConnection;
import java.sql.*;
import revpay.service.NotificationService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



public class WalletService {


    private static final Logger logger =
            LogManager.getLogger(WalletService.class);

    public void addMoney(int userId, double amount) throws Exception {

        if (amount <= 0)
            throw new Exception("Invalid amount");

        PreparedStatement ps =
                DBConnection.getConnection().prepareStatement(
                        "UPDATE wallets SET balance = balance + ? WHERE user_id=?");

        ps.setDouble(1, amount);
        ps.setInt(2, userId);

        ps.executeUpdate();
    }

    public void deductMoney(int userId, double amount) throws Exception {

        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);

        try {
            // 🔻 Deduct balance
            PreparedStatement deduct = con.prepareStatement(
                    "UPDATE wallets SET balance = balance - ? WHERE user_id=?"
            );
            deduct.setDouble(1, amount);
            deduct.setInt(2, userId);
            deduct.executeUpdate();

            // 🔍 Get updated balance
            PreparedStatement ps = con.prepareStatement(
                    "SELECT balance FROM wallets WHERE user_id=?"
            );
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            rs.next();

            double balance = rs.getDouble("balance");

            // 🚨 LOW BALANCE ALERT (HERE ONLY)
            if (balance < 500) {
                NotificationService notificationService = new NotificationService();
                notificationService.notify(
                        userId,
                        "Low wallet balance alert",
                        "ALERT"
                );
            }

            con.commit();

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

}
