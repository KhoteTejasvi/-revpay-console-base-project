package revpay.dao;

import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class InvoiceDAO {

    private static final Logger logger =
            LogManager.getLogger(InvoiceDAO.class);


    public void createInvoice(int businessId, String businessName, double amount) {

        String sql = "INSERT INTO invoices (business_id, business_name, amount, status) VALUES (?,?,?,?)";

        try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, businessId);
            ps.setString(2, businessName);   // ✅ FIXED
            ps.setDouble(3, amount);
            ps.setString(4, "PENDING");

            ps.executeUpdate();
            System.out.println("✅ Invoice created successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
