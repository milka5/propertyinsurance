package propertyinsurance;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private String id;
    private String contactDetails;
    private final List<Property> properties = new ArrayList<>();
    private final List<InsuranceApplication> applications = new ArrayList<>();
    private final List<Claim> claims = new ArrayList<>();
    private final List<InsurancePolicy> policies = new ArrayList<>();

    public Customer(String id, String contactDetails) {
        this.id = id;
        this.contactDetails = contactDetails;
    }

    public String getId() {
        return id;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public InsuranceApplication createInsuranceApplication(Property property) {
        properties.add(property);
        InsuranceApplication application = new InsuranceApplication(this, property);
        applications.add(application);
        return application;
    }

    public Claim submitClaim(InsurancePolicy policy, String description) {
        Claim claim = new Claim(policy, description);
        claims.add(claim);
        claim.submit();
        return claim;
    }

    public Claim submitClaim(InsurancePolicy policy, String description, double damageAmount) {
        Claim claim = new Claim(policy, description, damageAmount);
        claims.add(claim);
        claim.submit();
        return claim;
    }

    public List<InsurancePolicy> viewActivePolicies() {
        List<InsurancePolicy> activePolicies = new ArrayList<>();
        for (InsurancePolicy policy : policies) {
            if ("Active".equals(policy.getStatus())) {
                activePolicies.add(policy);
            }
        }
        return activePolicies;
    }

    public void addPolicy(InsurancePolicy policy) {
        policies.add(policy);
    }

    public List<InsuranceApplication> getApplications() {
        return new ArrayList<>(applications);
    }
}
