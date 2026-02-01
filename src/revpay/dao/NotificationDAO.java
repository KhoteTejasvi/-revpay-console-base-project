package revpay.dao;

import revpay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class NotificationDAO {

    public void create(int userId, String message, String type) throws Exception {

        Connection con = DBConnection.getConnection();

        // 🔔 CHECK USER PREFERENCE FIRST
        PreparedStatement checkPs = con.prepareStatement(
                "SELECT notifications_enabled FROM users WHERE id=?"
        );
        checkPs.setInt(1, userId);

        ResultSet rs = checkPs.executeQuery();
        if (rs.next()) {
            boolean enabled = rs.getBoolean("notifications_enabled");

            if (!enabled) {
                // 🚫 Notifications disabled → do nothing
                return;
            }
        }

        // ✅ Insert notification only if enabled
        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO notifications (user_id, message, type) VALUES (?,?,?)"
        );
        ps.setInt(1, userId);
        ps.setString(2, message);
        ps.setString(3, type);
        ps.executeUpdate();
    }


    public ResultSet getUserNotifications(int userId) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "SELECT message, type, is_read FROM notifications WHERE user_id=? ORDER BY id DESC"
        );


        ps.setInt(1, userId);
        return ps.executeQuery();
    }

    public void markAllAsRead(int userId) throws Exception {

        Connection con = DBConnection.getConnection();

        PreparedStatement ps = con.prepareStatement(
                "UPDATE notifications SET is_read = true WHERE user_id = ?"
        );

        ps.setInt(1, userId);
        ps.executeUpdate();
    }


}
