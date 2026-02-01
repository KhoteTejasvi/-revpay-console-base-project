package revpay.service;

import revpay.model.User;
import revpay.security.SessionManager;
import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class LoanService {

    private static final Logger logger =
            LogManager.getLogger(LoanService.class);


    // ================= APPLY LOAN =================
    public void applyLoan(int businessId, double amount, String purpose) throws Exception {

        Connection con = DBConnection.getConnection();

        // 🔹 get business name from session
        User user = SessionManager.getCurrentUser();
        String businessName = user.getName();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO loans " +
                        "(business_id, business_name, amount, purpose, status, repaid_amount) " +
                        "VALUES (?,?,?,?, 'PENDING', 0)"
        );

        ps.setInt(1, businessId);
        ps.setString(2, businessName);
        ps.setDouble(3, amount);
        ps.setString(4, purpose);

        ps.executeUpdate();

        logger.info("✅ Loan applied successfully");
    }

    // ================= VIEW LOANS =================
    public void viewLoans(int businessId) throws Exception {

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT amount, purpose, status, repaid_amount, created_at " +
                        "FROM loans WHERE business_id=?"
        );
        ps.setInt(1, businessId);

        ResultSet rs = ps.executeQuery();
        boolean found = false;

        logger.info("\n--- Your Loans ---");

        while (rs.next()) {
            found = true;
            System.out.println(
                    "₹" + rs.getDouble("amount") +
                            " | " + rs.getString("purpose") +
                            " | " + rs.getString("status") +
                            " | Repaid: ₹" + rs.getDouble("repaid_amount") +
                            " | " + rs.getTimestamp("created_at")
            );
        }

        if (!found) {
            logger.info("ℹ️ No loans found");
        }
    }
}
