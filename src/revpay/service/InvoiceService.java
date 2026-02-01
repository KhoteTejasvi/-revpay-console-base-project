package revpay.service;

import revpay.model.User;
import revpay.security.SessionManager;
import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class InvoiceService {

    private static final Logger logger =
            LogManager.getLogger(InvoiceService.class);

    // ================= CREATE INVOICE =================
    public void create(int businessId, String customerName, double amount) throws Exception {

        Connection con = DBConnection.getConnection();

        // 🔹 Get business from session
        User business = SessionManager.getCurrentUser();
        String businessName = business.getName();

        // 1️⃣ Find customer FIRST
        PreparedStatement userPs = con.prepareStatement(
                "SELECT id, user_type FROM users WHERE full_name=?"
        );
        userPs.setString(1, customerName);

        ResultSet rs = userPs.executeQuery();

        // ❌ Customer not found
        if (!rs.next()) {
            System.out.println("❌ Customer not found");
            return; // ⛔ STOP HERE
        }

        int customerId = rs.getInt("id");
        String userType = rs.getString("user_type");

        // ❌ Block BUSINESS users
        if (!"PERSONAL".equalsIgnoreCase(userType)) {
            System.out.println("❌ Invoices can only be created for PERSONAL users");
            return; // ⛔ STOP HERE (THIS IS CRITICAL)
        }

        // 2️⃣ Insert invoice (ONLY after validation)
        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO invoices " +
                        "(business_id, business_name, customer_name, amount, status) " +
                        "VALUES (?,?,?,?, 'PENDING')"
        );

        ps.setInt(1, businessId);
        ps.setString(2, businessName);
        ps.setString(3, customerName);
        ps.setDouble(4, amount);

        ps.executeUpdate();

        // 3️⃣ Notify customer
        NotificationService notificationService = new NotificationService();
        notificationService.notify(
                businessId,
                "New invoice created",
                "TRANSACTION"
        );


        System.out.println("=================================");
        System.out.println("✅ Invoice Created Successfully!");
        System.out.println("👤 Customer: " + customerName);
        System.out.println("💰 Amount: ₹" + amount);
        System.out.println("📢 Customer Notified");
        System.out.println("=================================");    }


    // ================= VIEW INVOICES =================
    public void viewInvoices(int businessId) throws Exception {

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT id, customer_name, amount, status, created_at " +
                        "FROM invoices WHERE business_id=?"
        );
        ps.setInt(1, businessId);

        ResultSet rs = ps.executeQuery();
        boolean found = false;

        logger.info("\n--- Your Invoices ---");

        while (rs.next()) {
            found = true;
            System.out.println(
                    "Invoice ID: " + rs.getInt("id") +
                            " | Customer: " + rs.getString("customer_name") +
                            " | Amount: ₹" + rs.getDouble("amount") +
                            " | Status: " + rs.getString("status") +
                            " | Date: " + rs.getTimestamp("created_at")
            );
        }

        if (!found) {
            logger.info("ℹ️ No invoices found");
        }
    }

    // ================= VIEW INVOICES FOR CUSTOMER =================
    public boolean viewInvoicesForCustomer(String customerName) throws Exception {

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT id, amount FROM invoices WHERE customer_name=? AND status='PENDING'"
        );
        ps.setString(1, customerName);

        ResultSet rs = ps.executeQuery();
        boolean found = false;

        logger.info("\n--- Your Pending Invoices ---");

        while (rs.next()) {
            found = true;
            System.out.println(
                    "Invoice ID: " + rs.getInt("id") +
                            " | Amount: ₹" + rs.getDouble("amount")
            );
        }

        if (!found) {
            logger.info("ℹ️ No pending invoices for you");
        }

        return found;
    }


    public void payInvoice(int invoiceId) throws Exception {

        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);

        try {
            // Current logged-in customer
            User customer = SessionManager.getCurrentUser();
            int customerId = customer.getId();
            String customerName = customer.getName();

            // 1️⃣ Fetch invoice details
            PreparedStatement invPs = con.prepareStatement(
                    "SELECT business_id, business_name, amount, status " +
                            "FROM invoices WHERE id=?"
            );
            invPs.setInt(1, invoiceId);

            ResultSet invRs = invPs.executeQuery();
            if (!invRs.next() || !"PENDING".equals(invRs.getString("status"))) {
                throw new Exception("Invoice not found or already paid");
            }

            int businessId = invRs.getInt("business_id");
            String businessName = invRs.getString("business_name");
            double amount = invRs.getDouble("amount");

            // 2️⃣ Check customer wallet balance
            PreparedStatement balPs = con.prepareStatement(
                    "SELECT balance FROM wallets WHERE user_id=?"
            );
            balPs.setInt(1, customerId);
            ResultSet balRs = balPs.executeQuery();
            balRs.next();

            if (balRs.getDouble("balance") < amount) {
                throw new Exception("Insufficient balance");
            }

            // 3️⃣ Deduct from customer wallet
            PreparedStatement deduct = con.prepareStatement(
                    "UPDATE wallets SET balance = balance - ? WHERE user_id=?"
            );
            deduct.setDouble(1, amount);
            deduct.setInt(2, customerId);
            deduct.executeUpdate();

            // 4️⃣ Credit business wallet
            PreparedStatement credit = con.prepareStatement(
                    "UPDATE wallets SET balance = balance + ? WHERE user_id=?"
            );
            credit.setDouble(1, amount);
            credit.setInt(2, businessId);
            credit.executeUpdate();

            // 5️⃣ Insert DEBIT transaction (customer → business)
            PreparedStatement debitTxn = con.prepareStatement(
                    "INSERT INTO transactions " +
                            "(sender_id, sender_name, receiver_id, receiver_name, amount, status, type) " +
                            "VALUES (?,?,?,?,?,?,?)"
            );
            debitTxn.setInt(1, customerId);
            debitTxn.setString(2, customerName);
            debitTxn.setInt(3, businessId);
            debitTxn.setString(4, businessName);
            debitTxn.setDouble(5, amount);
            debitTxn.setString(6, "SUCCESS");
            debitTxn.setString(7, "DEBIT");
            debitTxn.executeUpdate();

            // 6️⃣ Insert CREDIT transaction (business ← customer)
            PreparedStatement creditTxn = con.prepareStatement(
                    "INSERT INTO transactions " +
                            "(sender_id, sender_name, receiver_id, receiver_name, amount, status, type) " +
                            "VALUES (?,?,?,?,?,?,?)"
            );
            creditTxn.setInt(1, customerId);
            creditTxn.setString(2, customerName);
            creditTxn.setInt(3, businessId);
            creditTxn.setString(4, businessName);
            creditTxn.setDouble(5, amount);
            creditTxn.setString(6, "SUCCESS");
            creditTxn.setString(7, "CREDIT");
            creditTxn.executeUpdate();

            // 7️⃣ Mark invoice as PAID
            PreparedStatement pay = con.prepareStatement(
                    "UPDATE invoices SET status='PAID' WHERE id=?"
            );
            pay.setInt(1, invoiceId);
            pay.executeUpdate();

            con.commit();

            System.out.println("=================================");
            System.out.println("✅ Invoice Paid Successfully!");
            System.out.println("💰 Amount: ₹" + amount);
            System.out.println("🏢 Paid To: " + businessName);
            System.out.println("=================================");

        } catch (Exception e) {
            con.rollback();

            System.out.println("❌ Payment Failed: " + e.getMessage());

            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

}
