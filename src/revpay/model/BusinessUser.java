package revpay.model;

public class BusinessUser extends User {
    private String businessName;

    public BusinessUser() {
        this.userType = "BUSINESS";
    }
}
