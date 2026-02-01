package revpay.service;

import revpay.util.DBConnection;
import java.sql.*;
import java.util.Base64;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class PaymentMethodService {


    private static final Logger logger =
            LogManager.getLogger(PaymentMethodService.class);




    private String encrypt(String data) {
        return Base64.getEncoder().encodeToString(data.getBytes());
    }

    public void addCard(int userId, String cardNo) throws Exception {
        Connection con = DBConnection.getConnection();

        PreparedStatement clearDefault = con.prepareStatement(
                "UPDATE payment_methods SET is_default=false WHERE user_id=?"
        );
        clearDefault.setInt(1, userId);
        clearDefault.executeUpdate();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO payment_methods(user_id, card_no, is_default) VALUES (?, ?, true)"
        );
        ps.setInt(1, userId);
        ps.setString(2, encrypt(cardNo));
        ps.executeUpdate();

        logger.info("✅ Card added & set as default");
    }

    public void viewCards(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT card_no, is_default FROM payment_methods WHERE user_id=?"
        );
        ps.setInt(1, userId);

        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            System.out.println(
                    "Card: ****" +
                            rs.getString("card_no").substring(8) +
                            (rs.getBoolean("is_default") ? " [DEFAULT]" : "")
            );
        }
    }
}
