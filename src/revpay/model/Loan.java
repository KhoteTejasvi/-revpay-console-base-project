package revpay.model;

public class Loan {
    private int id;
    private int businessId;
    private double amount;
    private String status;
    private String purpose;
    private double repaidAmount;

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public double getRepaidAmount() {
        return repaidAmount;
    }

    public void setRepaidAmount(double repaidAmount) {
        this.repaidAmount = repaidAmount;
    }

}
