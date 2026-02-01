package revpay.service;

import revpay.util.DBConnection;
import java.sql.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class AnalyticsService {

    private static final Logger logger =
            LogManager.getLogger(AnalyticsService.class);


    public void showBusinessAnalytics(int businessId) throws Exception {

        Connection con = DBConnection.getConnection();

        System.out.println("\n===== Business Analytics =====");

        // 1️⃣ TOTAL TRANSACTIONS & TOTAL REVENUE
        PreparedStatement ps1 = con.prepareStatement(
                "SELECT COUNT(*) AS totalTx, COALESCE(SUM(amount),0) AS revenue " +
                        "FROM transactions " +
                        "WHERE receiver_id=? AND status='SUCCESS'"
        );
        ps1.setInt(1, businessId);

        ResultSet rs1 = ps1.executeQuery();
        if (rs1.next()) {
            System.out.println("Total Transactions: " + rs1.getInt("totalTx"));
            System.out.println("Total Revenue: ₹" + rs1.getDouble("revenue"));
        }

        // 2️⃣ OUTSTANDING INVOICES (FROM invoices TABLE)
        PreparedStatement ps2 = con.prepareStatement(
                "SELECT COUNT(*) AS pendingInvoices, COALESCE(SUM(amount),0) AS pendingAmount " +
                        "FROM invoices WHERE business_id=? AND status='PENDING'"
        );
        ps2.setInt(1, businessId);

        ResultSet rs2 = ps2.executeQuery();
        if (rs2.next()) {
            System.out.println("Pending Invoices: " + rs2.getInt("pendingInvoices"));
            System.out.println("Pending Invoice Amount: ₹" + rs2.getDouble("pendingAmount"));
        }

        // 3️⃣ TOP CUSTOMERS (BASED ON PAYMENT AMOUNT)
        PreparedStatement ps3 = con.prepareStatement(
                "SELECT sender_id, sender_name, SUM(amount) AS totalPaid " +
                        "FROM transactions " +
                        "WHERE receiver_id=? AND status='SUCCESS' " +
                        "GROUP BY sender_id, sender_name " +
                        "ORDER BY totalPaid DESC LIMIT 3"
        );
        ps3.setInt(1, businessId);

        ResultSet rs3 = ps3.executeQuery();
        System.out.println("\nTop Customers:");
        boolean found = false;
        while (rs3.next()) {
            found = true;
            System.out.println(
                    rs3.getString("sender_name") +
                            " (ID: " + rs3.getInt("sender_id") + ")" +
                            " → ₹" + rs3.getDouble("totalPaid")
            );
        }
        if (!found) {
            System.out.println("No customer data available.");
        }

        // 4️⃣ PAYMENT TRENDS (LAST 5 DAYS – SIMULATED OK)
        PreparedStatement ps4 = con.prepareStatement(
                "SELECT DATE(created_at) AS day, SUM(amount) AS dailyRevenue " +
                        "FROM transactions " +
                        "WHERE receiver_id=? AND status='SUCCESS' " +
                        "GROUP BY DATE(created_at) " +
                        "ORDER BY day DESC LIMIT 5"
        );
        ps4.setInt(1, businessId);

        ResultSet rs4 = ps4.executeQuery();
        System.out.println("\nRecent Payment Trends:");
        while (rs4.next()) {
            System.out.println(
                    rs4.getDate("day") + " → ₹" + rs4.getDouble("dailyRevenue")
            );
        }
    }
}

