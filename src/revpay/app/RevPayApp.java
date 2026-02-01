package revpay.app;

import revpay.service.*;
import revpay.util.DBConnection;
import revpay.service.TransactionService;
import revpay.service.MoneyRequestService;
import revpay.security.SessionManager;
import revpay.model.User;
import revpay.service.LoanService;
import revpay.service.InvoiceService;
import revpay.service.NotificationService;
import revpay.service.AnalyticsService;
import revpay.security.PinUtil;
import revpay.dao.CardDAO;
import revpay.util.AESUtil;



import java.sql.*;
import java.util.Scanner;


public class RevPayApp {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);
        AuthService authService = new AuthService();

        while (true) {
            System.out.println("\n===== RevPay Main Menu =====");
            System.out.println("1. Register Personal User");
            System.out.println("2. Register Business User");
            System.out.println("3. Login");
            System.out.println("4. Forgot Password");
            System.out.println("5. Exit");


            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> register(sc, authService, "PERSONAL");
                case 2 -> register(sc, authService, "BUSINESS");
                case 3 -> login(sc, authService);
                case 4 -> forgotPasswordUI(sc, authService);
                case 5 -> System.exit(0);
                default -> System.out.println("❌ Invalid option");
            }
        }
    }

    // ================= REGISTER =================
    private static void register(Scanner sc, AuthService authService, String type) throws Exception {

        System.out.print("Full Name: ");
        String name = sc.nextLine();

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Phone: ");
        String phone = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        System.out.print("Set Transaction PIN: ");
        String pin = sc.nextLine();

        authService.register(name, email, phone, password, pin, type);
        System.out.println("✅ Registration successful");
    }

    // ================= LOGIN =================
    private static void login(Scanner sc, AuthService authService) throws Exception {

        System.out.print("Email: ");
        String email = sc.nextLine();

        System.out.print("Password: ");
        String password = sc.nextLine();

        int userId = authService.login(email, password);
        if (userId == -1) {
//            System.out.println("❌ Invalid credentials");
            return;
        }

        String userType = getUserType(userId);
        System.out.println("✅ Welcome " + getUserName(userId) + " (" + userType + ")");

        if ("BUSINESS".equalsIgnoreCase(userType)) {
            businessMenu(sc, userId);
        } else {
            personalMenu(sc, userId);
        }
    }
    private static void forgotPasswordUI(Scanner sc, AuthService authService) {

        try {

            System.out.print("Enter Registered Email: ");
            String email = sc.nextLine();

            System.out.print("Enter New Password: ");
            String newPass = sc.nextLine();

            boolean success =
                    authService.forgotPassword(email, newPass);

            if (success) {
                System.out.println("✅ Password changed successfully.");
            } else {
                System.out.println("❌ Password reset failed.");
            }

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }


    // ================= PERSONAL MENU =================
    private static void personalMenu(Scanner sc, int userId) throws Exception {

        TransactionService transactionService = new TransactionService();
        MoneyRequestService moneyRequestService = new MoneyRequestService();
        WalletService walletService = new WalletService();
        InvoiceService invoiceService = new InvoiceService();


        while (true) {

            // 🔐 FORCE SESSION CHECK
            if (SessionManager.isSessionExpired()) {
                break;
            }

            User user = SessionManager.getCurrentUser();

            System.out.println("\n--- Personal User Menu ---");
            System.out.println("1. Send Money");
            System.out.println("2. Request Money");
            System.out.println("3. Add Money (Using Card)");
            System.out.println("4. View Transactions");
            System.out.println("5. View Wallet");
            System.out.println("6. View Notifications");
            System.out.println("7. Payment Methods");
            System.out.println("8. View / Accept / Decline Requests");
            System.out.println("9. View & Pay Invoice");
            System.out.println("10. Logout");
            System.out.print("Choose option: ");

            int ch = sc.nextInt();
            sc.nextLine();

            // 🔐 CHECK #2 — AFTER user interaction (🔥 THIS WAS MISSING)
            if (SessionManager.isSessionExpired()) {
                break;
            }


            switch (ch) {

                case 1 -> {
                    try {
                        System.out.print("Receiver User ID: ");
                        int receiverId = sc.nextInt();

                        System.out.print("Amount: ");
                        double amount = sc.nextDouble();
                        sc.nextLine();

                        System.out.print("Enter Transaction PIN: ");
                        String pin = sc.nextLine();


                       transactionService.send(userId, receiverId, amount, pin);
                        System.out.println("✅ Money sent successfully");

                    } catch (Exception e) {
                        System.out.println("❌ Transaction failed: " + e.getMessage());
                    }
                }

                case 2 -> {
                    System.out.print("User ID: ");
                    int toUser = sc.nextInt();

                    System.out.print("Amount: ");
                    double amt = sc.nextDouble();
                    sc.nextLine();

                    moneyRequestService.requestMoney(userId, toUser, amt);
                    System.out.println("✅ Money request sent");
                }

                case 3 -> {

                    if (!hasCard(userId)) {
                        System.out.println("ℹ️ No card found. Please add a card first.");
                        paymentMethodMenu(sc, userId);

                        if (!hasCard(userId)) {
                            System.out.println("❌ Card not added. Cannot add money.");
                            break;
                        }
                    }

                    System.out.print("Enter amount to add: ");
                    double amount = sc.nextDouble();
                    sc.nextLine();

                    walletService.addMoney(userId, amount);
                    System.out.println("✅ Money added successfully");
                }

                case 4 -> {
                    System.out.println("1. All Transactions");
                    System.out.println("2. Debit Transactions");
                    System.out.println("3. Credit Transactions");
                    System.out.print("Choose option: ");

                    int tChoice = sc.nextInt();
                    sc.nextLine();

                    switch (tChoice) {
                        case 1 -> transactionService.viewTransactions(userId);
                        case 2 -> transactionService.viewTransactionsByType(userId, "DEBIT");
                        case 3 -> transactionService.viewTransactionsByType(userId, "CREDIT");
                        default -> System.out.println("❌ Invalid option");
                    }

                }

                case 5 -> viewWallet(userId);
                case 6 -> new NotificationService().showNotifications(userId);
                case 7 -> paymentMethodMenu(sc, userId);

                case 8 -> {

                    MoneyRequestService requestService = new MoneyRequestService();
//                    TransactionService transactionService = new TransactionService();

                    // 1️⃣ SHOW REQUESTS
                    ResultSet rs = requestService.getPendingRequestsForUser(userId);

                    boolean found = false;

                    System.out.println("\n--- Pending Money Requests ---");

                    while (rs.next()) {
                        found = true;
                        System.out.println(
                                "Request ID: " + rs.getInt("id") +
                                        " | From User ID: " + rs.getInt("from_user_id")
                                        +
                                        " | Amount: ₹" + rs.getDouble("amount") +
                                        " | Status: " + rs.getString("status")
                        );
                    }

                    // 2️⃣ NO REQUESTS → BACK TO MENU
                    if (!found) {
                        System.out.println("ℹ️ No pending requests");
                        break;
                    }

                    // 3️⃣ ASK ACTION
                    System.out.print("\nEnter Request ID: ");
                    int requestId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Accept or Decline (A/D): ");
                    String choiceAction = sc.nextLine();

                    if (choiceAction.equalsIgnoreCase("A")) {

                        // 🔐 PIN REQUIRED
                        System.out.print("Enter Transaction PIN: ");
                        String pin = sc.nextLine();

                        // 🔄 ACCEPT + PAY
                        requestService.accept(requestId);
                        requestService.payAcceptedRequest(requestId, userId, pin);

                        System.out.println("✅ Request accepted & payment completed");

                    } else if (choiceAction.equalsIgnoreCase("D")) {

                        requestService.decline(requestId);
                        System.out.println("❌ Request declined");

                    } else {
                        System.out.println("❌ Invalid choice");
                    }
                }


                case 9 -> {
                    boolean hasInvoices = invoiceService.viewInvoicesForCustomer(
                            SessionManager.getCurrentUser().getName()
                    );

                    if (!hasInvoices) {
                        break; // 🔁 back to personal menu
                    }

                    System.out.print("\nEnter Invoice ID to pay (0 to cancel): ");
                    int invoiceId = sc.nextInt();
                    sc.nextLine();

                    if (invoiceId == 0) {
                        break;
                    }

                    System.out.print("Enter Transaction PIN: ");
                    String pin = sc.nextLine();

                    invoiceService.payInvoice(invoiceId);

                }




                case 10 -> { return; }

                default -> System.out.println("❌ Invalid option");
            }
        }

    }

    private static void paymentMethodMenu(Scanner sc, int userId) throws Exception {

        CardDAO cardDAO = new CardDAO();

        while (true) {
            System.out.println("\n--- Payment Methods ---");
            System.out.println("1. Add Card");
            System.out.println("2. View Cards");
            System.out.println("3. Set Default Card");
            System.out.println("4. Back");
            System.out.print("Choose option: ");

            int ch = sc.nextInt();
            sc.nextLine();

            // ================= ADD CARD =================
            if (ch == 1) {

                System.out.print("Card Number: ");
                String card = sc.nextLine();

                System.out.print("Expiry Date (MM/YY): ");
                String expiry = sc.nextLine();

                cardDAO.addCard(userId, card, expiry);

                System.out.println("✅ Card added securely (encrypted)");

            }
            // ================= VIEW CARDS =================
            else if (ch == 2) {

                ResultSet rs = cardDAO.viewCards(userId);
                boolean found = false;

                while (rs.next()) {
                    found = true;

                    String decrypted = AESUtil.decrypt(rs.getString("card_number"));
                    String last4 = decrypted.substring(decrypted.length() - 4);

                    System.out.println(
                            "💳 **** **** **** " + last4 +
                                    " | Exp: " + rs.getString("expiry") +
                                    (rs.getBoolean("is_default") ? " [DEFAULT]" : "")
                    );
                }

                if (!found) {
                    System.out.println("ℹ️ No cards added yet");
                }
            }
            // ================= SET DEFAULT =================
            else if (ch == 3) {

                System.out.print("Enter Card ID to set default: ");
                int cardId = sc.nextInt();
                sc.nextLine();

                cardDAO.setDefaultCard(cardId, userId);
                System.out.println("✅ Default card updated");
            }
            // ================= BACK =================
            else {
                return;
            }
        }
    }

    // ================= BUSINESS MENU =================
    private static void businessMenu(Scanner sc, int userId) throws Exception {

        TransactionService transactionService = new TransactionService();
        MoneyRequestService moneyRequestService = new MoneyRequestService();
        LoanService loanService = new LoanService();
        InvoiceService invoiceService = new InvoiceService();
        NotificationService notificationService = new NotificationService();
        AnalyticsService analyticsService = new AnalyticsService();

        User currentUser = SessionManager.getCurrentUser();



        while (true) {

            // 🔐 STEP 3.1 — FORCE SESSION CHECK (MOST IMPORTANT LINE)
            if (SessionManager.isSessionExpired()) {
                break; // ⬅️ exits to MAIN MENU
            }

            // 🔹 SAFE to get user now
            User user = SessionManager.getCurrentUser();

            System.out.println("\n--- Business User Menu ---");
            System.out.println("1. Send Money");
            System.out.println("2. Request Money");
            System.out.println("3. Add Money (Using Card)");
            System.out.println("4. Apply Loan");
            System.out.println("5. View Loans");
            System.out.println("6. Create Invoice");
            System.out.println("7. View Invoices");
            System.out.println("8. View Transactions");
            System.out.println("9. View Notifications");
            System.out.println("10. View / Accept / Decline Requests");
            System.out.println("11. View Business Analytics");
            System.out.println("12. Logout");
            System.out.print("Choose option: ");


            int ch = sc.nextInt();
            sc.nextLine();

            // 🔐 CHECK #2 — AFTER user interaction (🔥 THIS WAS MISSING)
            if (SessionManager.isSessionExpired()) {
                break;
            }

            switch (ch) {

                case 1 -> { // SEND MONEY
                    System.out.print("Enter Receiver User ID: ");
                    int receiverId = sc.nextInt();

                    System.out.print("Enter Amount: ");
                    double amount = sc.nextDouble();
                    sc.nextLine();

                    System.out.print("Enter Transaction PIN: ");
                    String pin = sc.nextLine();

                    transactionService.send(
                            currentUser.getId(),
                            receiverId,
                            amount,
                            pin
                    );

                    System.out.println("✅ Money sent successfully");
                }

                case 2 -> { // REQUEST MONEY
                    System.out.print("Enter Receiver User ID: ");
                    int receiverId = sc.nextInt();

                    System.out.print("Enter Amount: ");
                    double amount = sc.nextDouble();
                    sc.nextLine();

                    moneyRequestService.requestMoney(
                            currentUser.getId(),
                            receiverId,
                            amount
                    );

                    System.out.println("✅ Money request sent");
                }

                case 3 -> { // ADD MONEY (BUSINESS)
                    WalletService walletService = new WalletService();

                    if (!hasCard(currentUser.getId())) {
                        System.out.println("ℹ️ No card found. Please add a card first.");
                        paymentMethodMenu(sc, currentUser.getId());

                        if (!hasCard(currentUser.getId())) {
                            System.out.println("❌ Card not added. Cannot add money.");
                            break;
                        }
                    }

                    System.out.print("Enter amount to add: ");
                    double amount = sc.nextDouble();
                    sc.nextLine();

                    walletService.addMoney(currentUser.getId(), amount);
                    System.out.println("✅ Money added to business wallet");
                }


                case 4 -> { // APPLY LOAN
                    System.out.print("Enter Loan Amount: ");
                    double amt = sc.nextDouble();
                    sc.nextLine();

                    System.out.print("Enter Loan Purpose: ");
                    String purpose = sc.nextLine();

                    loanService.applyLoan(
                            currentUser.getId(),
                            amt,
                            purpose
                    );

                }

                case 5 -> {
                    loanService.viewLoans(currentUser.getId());
                }


                case 6 -> { // CREATE INVOICE
                    System.out.print("Enter Customer Name: ");
                    String customerName = sc.nextLine();

                    System.out.print("Enter Invoice Amount: ");
                    double amt = sc.nextDouble();
                    sc.nextLine();

                    invoiceService.create(
                            currentUser.getId(),
                            customerName,
                            amt
                    );


//                    System.out.println("✅ Invoice created successfully");
                }



                case 7 -> { // VIEW INVOICES (BUSINESS - READ ONLY)
                    invoiceService.viewInvoices(currentUser.getId());
                }


                case 8-> {
                    System.out.println("1. All Transactions");
                    System.out.println("2. Debit Transactions");
                    System.out.println("3. Credit Transactions");
                    System.out.print("Choose option: ");

                    int tChoice = sc.nextInt();
                    sc.nextLine();

                    switch (tChoice) {
                        case 1 -> transactionService.viewTransactions(userId);
                        case 2 -> transactionService.viewTransactionsByType(userId, "DEBIT");
                        case 3 -> transactionService.viewTransactionsByType(userId, "CREDIT");
                        default -> System.out.println("❌ Invalid option");
                    }
                }

                case 9 -> notificationService.showNotifications(currentUser.getId());
                case 10 -> moneyRequestService.viewRequests();



                case 11 -> analyticsService.showBusinessAnalytics(userId);


                case 12 -> {
                    SessionManager.logout();
                    return;
                }

                default -> System.out.println("❌ Invalid option");
            }

        }
    }

    // ================= HELPERS =================
    private static boolean hasCard(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM cards WHERE user_id=?"
        );
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        rs.next();
        return rs.getInt(1) > 0;
    }


    private static void viewWallet(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT balance FROM wallets WHERE user_id=?");
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            System.out.println("💰 Wallet Balance: ₹" + rs.getDouble("balance"));
        }
    }

    private static String getUserName(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT full_name FROM users WHERE id=?");
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString(1) : "User";
    }

    private static String getUserType(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT user_type FROM users WHERE id=?");
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();
        return rs.next() ? rs.getString(1) : "PERSONAL";
    }

    // ================= BUSINESS FEATURES =================
    private static void applyLoan(Scanner sc, int userId) throws Exception {

        System.out.print("Loan Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO loans (business_id, business_name, amount) VALUES (?,?,?)");

        ps.setInt(1, userId);
        ps.setString(2, getUserName(userId));
        ps.setDouble(3, amount);
        ps.executeUpdate();

        System.out.println("✅ Loan applied");
    }

    private static void viewLoans(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT amount, status, created_at FROM loans WHERE business_id=?");
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            System.out.println("₹" + rs.getDouble("amount") +
                    " | " + rs.getString("status") +
                    " | " + rs.getTimestamp("created_at"));
        }
    }

    private static void createInvoice(Scanner sc, int userId) throws Exception {

        System.out.print("Customer Name: ");
        String customer = sc.nextLine();

        System.out.print("Amount: ");
        double amount = sc.nextDouble();
        sc.nextLine();

        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO invoices (business_id, business_name, customer_name, amount) VALUES (?,?,?,?)");

        ps.setInt(1, userId);
        ps.setString(2, getUserName(userId));
        ps.setString(3, customer);
        ps.setDouble(4, amount);
        ps.executeUpdate();

        System.out.println("✅ Invoice created");
    }

    private static void viewInvoices(int userId) throws Exception {
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT customer_name, amount, status FROM invoices WHERE business_id=?");
        ps.setInt(1, userId);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            System.out.println(
                    rs.getString("customer_name") +
                            " | ₹" + rs.getDouble("amount") +
                            " | " + rs.getString("status"));
        }
    }
    public void payInvoice(int invoiceId, int customerId, String pin) throws Exception {

        User user = SessionManager.getCurrentUser();

        // 🔐 PIN verification
        if (!PinUtil.verifyPin(pin, user.getTransactionPin())) {
            throw new Exception("Invalid Transaction PIN");
        }

        Connection con = DBConnection.getConnection();
        con.setAutoCommit(false);

        try {
            // 🔍 get invoice amount
            PreparedStatement ps1 = con.prepareStatement(
                    "SELECT amount, status FROM invoices WHERE id=?"
            );
            ps1.setInt(1, invoiceId);
            ResultSet rs = ps1.executeQuery();

            if (!rs.next() || !"PENDING".equals(rs.getString("status"))) {
                throw new Exception("Invoice not payable");
            }

            double amount = rs.getDouble("amount");

            // 💰 check wallet balance
            PreparedStatement ps2 = con.prepareStatement(
                    "SELECT balance FROM wallets WHERE user_id=?"
            );
            ps2.setInt(1, customerId);
            ResultSet rs2 = ps2.executeQuery();
            rs2.next();

            if (rs2.getDouble("balance") < amount) {
                throw new Exception("Insufficient balance");
            }

            // 🔻 deduct wallet
            PreparedStatement deduct = con.prepareStatement(
                    "UPDATE wallets SET balance = balance - ? WHERE user_id=?"
            );
            deduct.setDouble(1, amount);
            deduct.setInt(2, customerId);
            deduct.executeUpdate();

            // ✅ mark invoice PAID
            PreparedStatement pay = con.prepareStatement(
                    "UPDATE invoices SET status='PAID' WHERE id=?"
            );
            pay.setInt(1, invoiceId);
            pay.executeUpdate();

            con.commit();
            System.out.println("✅ Invoice paid successfully");

        } catch (Exception e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

}
