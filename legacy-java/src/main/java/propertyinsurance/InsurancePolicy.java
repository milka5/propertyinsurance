package propertyinsurance;

public class InsurancePolicy {
    private String policyNumber;
    private String status;
    private final Customer customer;
    private final InsuranceApplication application;

    public InsurancePolicy(String policyNumber, Customer customer) {
        this(policyNumber, customer, null);
    }

    public InsurancePolicy(
            String policyNumber,
            Customer customer,
            InsuranceApplication application) {
        this.policyNumber = policyNumber;
        this.customer = customer;
        this.application = application;
        this.status = "WaitingForActivation";
    }

    public void activate() {
        if (!"WaitingForActivation".equals(status)) {
            return;
        }
        if (application == null
                || !"PremiumCalculated".equals(application.getStatus())) {
            System.out.println(
                    "Поліс не активовано: тариф за заявкою ще не розраховано.");
            return;
        }
        status = "Active";
        System.out.println("Поліс " + policyNumber + " активовано.");
        customer.addPolicy(this);
    }

    public boolean updateStatus(String status) {
        if ("Active".equals(this.status)
                && ("Completed".equals(status) || "Cancelled".equals(status) || "Active".equals(status))) {
            this.status = status;
            System.out.println("Статус поліса " + policyNumber + " змінено на " + status + ".");
            return true;
        }
        System.out.println("Оновлення поліса " + policyNumber + " у поточному стані " + this.status + " неможливе.");
        return false;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public String getStatus() {
        return status;
    }

    public Customer getCustomer() {
        return customer;
    }

    public boolean isActive() {
        return "Active".equals(status);
    }
}
