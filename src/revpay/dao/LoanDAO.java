package revpay.dao;

import revpay.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;


public class LoanDAO {

public void applyLoan(int userId, double amount, String purpose) throws Exception {

    Connection con = DBConnection.getConnection();

    PreparedStatement ps = con.prepareStatement(
            "INSERT INTO loans (business_id, amount, purpose, repaid_amount) VALUES (?, ?, ?, 0)"
    );

    ps.setInt(1, userId);
    ps.setDouble(2, amount);
    ps.setString(3, purpose);

    ps.executeUpdate();
}

}
