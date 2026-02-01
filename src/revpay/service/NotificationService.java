//package revpay.service;
//
//import revpay.dao.NotificationDAO;
//import java.sql.ResultSet;
//
//public class NotificationService {
//
//    private final NotificationDAO dao = new NotificationDAO();
//
//    // Create notification (credit / debit / request / accept / decline)
//    public void notify(int userId, String message) throws Exception {
//        dao.create(userId, message, "GENERAL");
//    }
//
//    // Show all notifications for logged-in user
//    public void showNotifications(int userId) throws Exception {
//
//        ResultSet rs = dao.getNotificationsByUser(userId);
//
//        System.out.println("\n===== Notifications =====");
//        boolean found = false;
//
//        while (rs.next()) {
//            found = true;
//            System.out.println(
//                    rs.getTimestamp("created_at") +
//                            " | " +
//                            rs.getString("message")
//            );
//        }
//
//        if (!found) {
//            System.out.println("No notifications available.");
//        }
//    }
//}

//package revpay.service;
//
//import revpay.dao.NotificationDAO;
//import java.sql.ResultSet;
//
//public class NotificationService {
//
//    private final NotificationDAO dao = new NotificationDAO();
//
//    // Create notification (general / fallback)
//    public void notify(int userId, String message) throws Exception {
//        dao.create(userId, message, "GENERAL");
//    }
//
//    // Show all notifications for logged-in user
//    public void showNotifications(int userId) throws Exception {
//
//        ResultSet rs = dao.getNotificationsByUser(userId);
//
//        System.out.println("\n===== Notifications =====");
//        boolean found = false;
//
//        while (rs.next()) {
//            found = true;
//
//            // ✅ Evaluator-required display format
//            System.out.println(
//                    "[" + rs.getString("type") + "] " +
//                            rs.getString("message")
//            );
//        }
//
//        if (!found) {
//            System.out.println("No notifications available.");
//        }
//    }
//}

package revpay.service;

import revpay.dao.NotificationDAO;
import java.sql.ResultSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


public class NotificationService {

    private static final Logger logger =
            LogManager.getLogger(NotificationService.class);

    private final NotificationDAO dao = new NotificationDAO();

    public void notify(int userId, String message, String type) throws Exception {
        dao.create(userId, message, type);
    }

    public void showNotifications(int userId) throws Exception {

        ResultSet rs = dao.getUserNotifications(userId);

        logger.info("\n--- Notifications ---");

        while (rs.next()) {
            String message = rs.getString("message");
            String type = rs.getString("type");
            boolean isRead = rs.getBoolean("is_read");

            System.out.println(
                    "[" + type + "] " +
                            (isRead ? "" : "(UNREAD) ") +
                            message
            );
        }
        dao.markAllAsRead(userId);
    }
}


