package revpay.service;

import revpay.security.PinUtil;
import revpay.util.DBConnection;
import revpay.dao.NotificationDAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashSet;
import java.util.Set;


public class TransactionService {

    private static final Logger logger = LogManager.getLogger(TransactionService.class);


    // ================= SEND MONEY =================
    public void send(int senderId, int receiverId, double amount, String inputPin) throws Exception {

        if (senderId == receiverId) {
            throw new Exception("Cannot send money to yourself");
        }

        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);

        try {
            // 🔐 VERIFY TRANSACTION PIN
            PreparedStatement pinPs =
                    con.prepareStatement("SELECT transaction_pin FROM users WHERE id=?");
            pinPs.setInt(1, senderId);
            ResultSet pinRs = pinPs.executeQuery();

            if (!pinRs.next() ||
                    !PinUtil.verifyPin(inputPin, pinRs.getString("transaction_pin"))) {
                throw new Exception("Invalid Transaction PIN");
            }

            // ✅ CHECK SENDER WALLET
            PreparedStatement balPs =
                    con.prepareStatement("SELECT balance FROM wallets WHERE user_id=?");
            balPs.setInt(1, senderId);
            ResultSet balRs = balPs.executeQuery();

            if (!balRs.next()) {
                throw new Exception("Sender wallet not found");
            }

            double balance = balRs.getDouble("balance");
            if (balance < amount) {
                throw new Exception("Insufficient balance");
            }

            // ✅ CHECK RECEIVER WALLET
            PreparedStatement recvPs =
                    con.prepareStatement("SELECT user_id FROM wallets WHERE user_id=?");
            recvPs.setInt(1, receiverId);
            ResultSet recvRs = recvPs.executeQuery();

            if (!recvRs.next()) {
                throw new Exception("Receiver wallet not found");
            }

            // 🔍 GET USER NAMES ONCE
            String senderName = getName(senderId);
            String receiverName = getName(receiverId);

            // ➖ UPDATE SENDER BALANCE
            PreparedStatement debitWallet =
                    con.prepareStatement("UPDATE wallets SET balance = balance - ? WHERE user_id=?");
            debitWallet.setDouble(1, amount);
            debitWallet.setInt(2, senderId);
            debitWallet.executeUpdate();

            // ➕ UPDATE RECEIVER BALANCE
            PreparedStatement creditWallet =
                    con.prepareStatement("UPDATE wallets SET balance = balance + ? WHERE user_id=?");
            creditWallet.setDouble(1, amount);
            creditWallet.setInt(2, receiverId);
            creditWallet.executeUpdate();

            // 🧾 SENDER → DEBIT TRANSACTION
            PreparedStatement debitTxn = con.prepareStatement(
                    "INSERT INTO transactions (sender_id, sender_name, receiver_id, receiver_name, amount, status, type) " +
                            "VALUES (?,?,?,?,?,?,?)"
            );

            debitTxn.setInt(1, senderId);
            debitTxn.setString(2, senderName);
            debitTxn.setInt(3, receiverId);
            debitTxn.setString(4, receiverName);
            debitTxn.setDouble(5, amount);
            debitTxn.setString(6, "SUCCESS");
            debitTxn.setString(7, "DEBIT");
            debitTxn.executeUpdate();

            // 🧾 RECEIVER → CREDIT TRANSACTION
            PreparedStatement creditTxn = con.prepareStatement(
                    "INSERT INTO transactions (sender_id, sender_name, receiver_id, receiver_name, amount, status, type) " +
                            "VALUES (?,?,?,?,?,?,?)"
            );

            creditTxn.setInt(1, senderId);
            creditTxn.setString(2, senderName);
            creditTxn.setInt(3, receiverId);
            creditTxn.setString(4, receiverName);
            creditTxn.setDouble(5, amount);
            creditTxn.setString(6, "SUCCESS");
            creditTxn.setString(7, "CREDIT");
            creditTxn.executeUpdate();

            // 🔔 NOTIFICATIONS
            NotificationDAO notificationDAO = new NotificationDAO();

            notificationDAO.create(
                    receiverId,
                    "₹" + amount + " received from " + senderName,
                    "TRANSACTION"
            );

            notificationDAO.create(
                    senderId,
                    "₹" + amount + " sent to " + receiverName,
                    "TRANSACTION"
            );

            // 🔔 LOW BALANCE ALERT
            if (balance - amount < 500) {
                notificationDAO.create(
                        senderId,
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
//
//    // ================= VIEW TRANSACTIONS =================
/// ================= VIEW ALL TRANSACTIONS =================
public void viewTransactions(int userId) throws Exception {

    Connection con = DBConnection.getConnection();

    PreparedStatement ps = con.prepareStatement(
            "SELECT sender_id, sender_name, receiver_id, receiver_name, amount, type, created_at " +
                    "FROM transactions " +
                    "WHERE (sender_id=? AND type='DEBIT') " +
                    "   OR (receiver_id=? AND type='CREDIT') " +
                    "ORDER BY created_at DESC"
    );

    ps.setInt(1, userId);
    ps.setInt(2, userId);


    ResultSet rs = ps.executeQuery();

    logger.info("\n===== ALL TRANSACTIONS =====");

    boolean found = false;

    while (rs.next()) {
        found = true;

        String txnType = rs.getString("type");
        double amount = rs.getDouble("amount");

        if ("DEBIT".equals(txnType)) {
            System.out.println(
                    "DEBIT  | ₹" + amount +
                            " | To: " + rs.getString("receiver_name") +
                            " | Date: " + rs.getTimestamp("created_at")
            );
        } else {
            System.out.println(
                    "CREDIT | ₹" + amount +
                            " | From: " + rs.getString("sender_name") +
                            " | Date: " + rs.getTimestamp("created_at")
            );
        }

    }

    if (!found) {
        logger.info("ℹ️ No transactions found.");
    }
}

    // ================= VIEW TRANSACTIONS BY TYPE (FILTER) =================
public void viewTransactionsByType(int userId, String type) throws Exception {

    Connection con = DBConnection.getConnection();

    PreparedStatement ps = con.prepareStatement(
            "SELECT sender_id, sender_name, receiver_id, receiver_name, amount, type, created_at " +
                    "FROM transactions " +
                    "WHERE ((sender_id=? AND type='DEBIT') OR (receiver_id=? AND type='CREDIT')) " +
                    "AND type=? " +
                    "ORDER BY created_at DESC"
    );

    ps.setInt(1, userId);
    ps.setInt(2, userId);
    ps.setString(3, type);


    ResultSet rs = ps.executeQuery();

    logger.info("\n===== " + type + " TRANSACTIONS =====");

    boolean found = false;

    while (rs.next()) {
        found = true;

        String txnType = rs.getString("type");
        double amount = rs.getDouble("amount");

        if ("DEBIT".equals(txnType)) {
            System.out.println(
                    "DEBIT  | ₹" + amount +
                            " | To: " + rs.getString("receiver_name") +
                            " | Date: " + rs.getTimestamp("created_at")
            );
        } else {
            System.out.println(
                    "CREDIT | ₹" + amount +
                            " | From: " + rs.getString("sender_name") +
                            " | Date: " + rs.getTimestamp("created_at")
            );
        }

    }

    if (!found) {
        System.out.println("ℹ️ No " + type + " transactions found.");
    }
}



    // ================= GET USER NAME =================
    private String getName(int id) throws Exception {

        PreparedStatement ps =
                DBConnection.getConnection().prepareStatement(
                        "SELECT full_name FROM users WHERE id=?");
        ps.setInt(1, id);
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            throw new Exception("User not found with ID: " + id);
        }

        return rs.getString("full_name");
    }
}
