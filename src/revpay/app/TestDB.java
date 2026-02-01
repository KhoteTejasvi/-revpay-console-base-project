package revpay.app;

import revpay.util.DBConnection;

public class TestDB {
    public static void main(String[] args) {
        try {
            DBConnection.getConnection();
            System.out.println("✅ DATABASE CONNECTED SUCCESSFULLY");
        } catch (Exception e) {
            System.out.println("❌ DATABASE CONNECTION FAILED");
            e.printStackTrace();
        }
    }
}
