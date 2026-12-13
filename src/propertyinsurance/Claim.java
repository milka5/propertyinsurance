package propertyinsurance;

public class Claim {
    private String description;
    private String status;
    private final InsurancePolicy policy;
    private double damageAmount;

    public Claim(InsurancePolicy policy, String description) {
        this(policy, description, 0);
    }

    public Claim(InsurancePolicy policy, String description, double damageAmount) {
        this.policy = policy;
        this.description = description;
        this.damageAmount = damageAmount;
        this.status = "Draft";
    }

    public void submit() {
        if (!"Draft".equals(status)) {
            return;
        }
        if (policy == null || !policy.isActive()) {
            status = "ClaimRejected";
            System.out.println("Прийняття страхової заяви відхилено: поліс не активний.");
        } else {
            status = "ClaimSubmitted";
            System.out.println("Страхова заява подана та очікує оцінки збитків.");
        }
    }

    public void approve() {
        if ("Assessing".equals(status) && damageAmount > 0) {
            status = "Approved";
        }
    }

    public void markAssessing() {
        if ("ClaimSubmitted".equals(status)) {
            status = "Assessing";
        }
    }

    public void markZeroDamage() {
        if ("Assessing".equals(status) && !(damageAmount > 0)) {
            status = "ZeroDamage";
        }
    }

    public void markNoPayment() {
        if ("ZeroDamage".equals(status)) {
            status = "NoPayment";
        }
    }

    public void markPaymentAccrued() {
        if ("Approved".equals(status)) {
            status = "PaymentAccrued";
        }
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public InsurancePolicy getPolicy() {
        return policy;
    }

    public double getDamageAmount() {
        return damageAmount;
    }

    public void setDamageAmount(double damageAmount) {
        this.damageAmount = damageAmount;
    }
}
