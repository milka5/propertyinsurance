package propertyinsurance;

public class Payment {
    private double amount;
    private String status;
    private final Claim claim;
    private final InsurancePolicy policy;

    public Payment(Claim claim, InsurancePolicy policy, double amount) {
        this.claim = claim;
        this.policy = policy;
        this.amount = amount;
        this.status = "NotAccrued";
    }

    public final double calculateAmount() {
        status = "Accrued";
        return amount;
    }

    public void markSimulated() {
        status = "ConsoleSimulated";
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public Claim getClaim() {
        return claim;
    }

    public InsurancePolicy getPolicy() {
        return policy;
    }
}
