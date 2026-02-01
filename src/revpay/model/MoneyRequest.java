package revpay.model;

public class MoneyRequest {

    private final int fromUserId;
    private final double amount;

    public MoneyRequest(int fromUserId, double amount) {
        this.fromUserId = fromUserId;
        this.amount = amount;
    }

    public int getSenderId() {
        return fromUserId;
    }

    public double getAmount() {
        return amount;
    }
}
