package revpay.service;
import java.util.Scanner;

import revpay.dao.MoneyRequestDAO;
import revpay.security.SessionManager;
import revpay.model.User;
import java.sql.ResultSet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



public class MoneyRequestService {
    private static final Logger logger =
            LogManager.getLogger(MoneyRequestService.class);


    private final MoneyRequestDAO dao = new MoneyRequestDAO();
    TransactionService transactionService = new TransactionService();

    public ResultSet getPendingRequestsForUser(int userId) throws Exception {
        return dao.getPendingRequests(userId);
    }

    // 🔹 REQUEST MONEY (FIX FOR ERROR)

    public void requestMoney(int senderId, int receiverId, double amount) throws Exception {
        dao.createRequest(senderId, receiverId, amount);

        NotificationService notificationService = new NotificationService();

        notificationService.notify(
                receiverId,
                "Money request of ₹" + amount + " received",
                "REQUEST"
        );

    }

    // 🔹 View incoming requests
    public void viewRequests() throws Exception {

        User user = SessionManager.getCurrentUser();
        Scanner sc = new Scanner(System.in);

        ResultSet rs = dao.getPendingRequests(user.getId());

        boolean found = false;

        logger.info("\n--- Pending Money Requests ---");

        while (rs.next()) {
            found = true;

            int requestId = rs.getInt("id");
            double amount = rs.getDouble("amount");
            String senderName = rs.getString("sender_name");

            System.out.println(
                    "Request ID: " + requestId +
                            " | From: " + senderName +
                            " | Amount: ₹" + amount
            );

            logger.info("1. Accept");
            logger.info("2. Decline");
            logger.info("0. Skip");

            logger.info("Choose option: ");
            int choice = sc.nextInt();

            if (choice == 1) {
                logger.info("Enter Transaction PIN: ");
                String pin = sc.next();
                payAcceptedRequest(requestId, user.getId(), pin);
            }
            else if (choice == 2) {
                decline(requestId);
            }
        }

        if (!found) {
            logger.info("ℹ️ No pending requests.");
        }
    }

    public void payAcceptedRequest(int requestId, int receiverId, String pin) throws Exception {

        ResultSet rs = dao.getRequestByIdAnyStatus(requestId);

        if (!rs.next()) {
            System.out.println("❌ Request not found");
            return;
        }

        int senderId = rs.getInt("from_user_id");   // requester
        double amount = rs.getDouble("amount");

        // 💸 Transfer money (PIN verified inside)
        transactionService.send(receiverId, senderId, amount, pin);

        // ✅ Update request status
        dao.updateStatus(requestId, "ACCEPTED");

        NotificationService notificationService = new NotificationService();

        // 🔔 Notify requester (IMPORTANT)
        notificationService.notify(
                senderId,
                "Your money request of ₹" + amount + " was accepted",
                "REQUEST"
        );

        // 🔔 Notify payer (optional but good)
        notificationService.notify(
                receiverId,
                "You paid ₹" + amount + " for a money request",
                "REQUEST"
        );

        // ✅ Console confirmation
        logger.info("✅ Money request accepted successfully.");
        logger.info("💸 ₹" + amount + " paid.");
    }





    // 🔹 Accept request
    public void accept(int requestId) throws Exception {
        dao.updateStatus(requestId, "ACCEPTED");
        System.out.println("✅ Request accepted");
    }

    // 🔹 Decline request
    public void decline(int requestId) throws Exception {

        ResultSet rs = dao.getRequestByIdAnyStatus(requestId);

        if (!rs.next()) {
            System.out.println("❌ Request not found");
            return;
        }

        int senderId = rs.getInt("from_user_id");
        double amount = rs.getDouble("amount");

        dao.updateStatus(requestId, "DECLINED");

        NotificationService notificationService = new NotificationService();
        notificationService.notify(
                senderId,
                "Your money request of ₹" + amount + " was declined",
                "REQUEST"
        );

        System.out.println("❌ Request declined");
    }


    // 🔹 Cancel request (sender side)
    public void cancel(int requestId) throws Exception {
        dao.updateStatus(requestId, "CANCELLED");
        System.out.println("🚫 Request cancelled");
    }
}
