package propertyinsurance;

public class InsuranceApplication {
    private String status;
    private final Customer customer;
    private final Property property;

    public InsuranceApplication(Customer customer, Property property) {
        this.customer = customer;
        this.property = property;
        this.status = "Draft";
    }

    public void submit() {
        if (property.isValid()) {
            status = "Submitted";
            System.out.println("Заявка подана та очікує перегляду.");
        } else {
            reject();
        }
    }

    public void reject() {
        status = "Rejected";
        System.out.println("Заявка відхилена: майно має неповні відомості.");
    }

    public void markUnderReview() {
        if ("Submitted".equals(status)) {
            status = "UnderReview";
        }
    }

    public void markAssessed() {
        if ("UnderReview".equals(status)) {
            status = "Assessed";
        }
    }

    public void markPremiumCalculated() {
        if ("Assessed".equals(status)) {
            status = "PremiumCalculated";
        }
    }

    public void accept() {
        if ("PremiumCalculated".equals(status)) {
            status = "Accepted";
        }
    }

    public String getStatus() {
        return status;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Property getProperty() {
        return property;
    }
}
