package revpay.dao;

import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MoneyRequestDAO {

    // ✅ CREATE MONEY REQUEST (MANDATORY)
    public void createRequest(int senderId, int receiverId, double amount) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO money_requests (from_user_id, to_user_id, amount, status) VALUES (?,?,?,?)"
        );

        ps.setInt(1, senderId);
        ps.setInt(2, receiverId);
        ps.setDouble(3, amount);
        ps.setString(4, "PENDING");

        ps.executeUpdate();
    }

    public ResultSet getRequestByIdAnyStatus(int requestId) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM money_requests WHERE id=?"
        );

        ps.setInt(1, requestId);
        return ps.executeQuery();
    }

    // ✅ ACCEPT REQUEST
    public void acceptRequest(int requestId) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE money_requests SET status='ACCEPTED' WHERE id=?"
        );

        ps.setInt(1, requestId);
        ps.executeUpdate();
    }

    // ✅ DECLINE REQUEST
    public void declineRequest(int requestId) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE money_requests SET status='DECLINED' WHERE id=?"
        );

        ps.setInt(1, requestId);
        ps.executeUpdate();
    }

    // ✅ ACCEPT / DECLINE / CANCEL (COMMON METHOD)
    public void updateStatus(int requestId, String status) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE money_requests SET status=? WHERE id=?"
        );

        ps.setString(1, status);
        ps.setInt(2, requestId);

        ps.executeUpdate();
    }

    public ResultSet getPendingRequests(int userId) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "SELECT mr.id, mr.amount, mr.status, mr.from_user_id, " +
                        "u.full_name AS sender_name " +
                        "FROM money_requests mr " +
                        "JOIN users u ON mr.from_user_id = u.id " +
                        "WHERE mr.to_user_id = ? AND mr.status = 'PENDING'"
        );

        ps.setInt(1, userId);
        return ps.executeQuery();
    }

}

