package revpay.dao;

import revpay.util.AESUtil;
import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class CardDAO {

    private static final Logger logger =
            LogManager.getLogger(CardDAO.class);


    public void addCard(int userId, String cardNumber, String expiry) throws Exception {

        String encryptedCard = AESUtil.encrypt(cardNumber);

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO cards(user_id, card_number, expiry, is_default) VALUES (?,?,?,false)"
        );

        ps.setInt(1, userId);
        ps.setString(2, encryptedCard);
        ps.setString(3, expiry);
        ps.executeUpdate();
    }

    public ResultSet viewCards(int userId) throws Exception {

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT id, card_number, expiry, is_default FROM cards WHERE user_id=?"
        );
        ps.setInt(1, userId);
        return ps.executeQuery();
    }

    public void setDefaultCard(int cardId, int userId) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement reset = con.prepareStatement(
                "UPDATE cards SET is_default=false WHERE user_id=?"
        );
        reset.setInt(1, userId);
        reset.executeUpdate();

        PreparedStatement set = con.prepareStatement(
                "UPDATE cards SET is_default=true WHERE id=?"
        );
        set.setInt(1, cardId);
        set.executeUpdate();
    }
}
