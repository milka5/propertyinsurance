package propertyinsurance;

public class DamageAssessment extends Assessment {
    private final Claim claim;
    private double damageAmount;

    public DamageAssessment(Claim claim) {
        super("DAMAGE-" + claim.getPolicy().getPolicyNumber());
        this.claim = claim;
    }

    public Claim getClaim() {
        return claim;
    }

    @Override
    public double evaluate() {
        damageAmount = claim.getDamageAmount();
        setAmount(damageAmount);
        return damageAmount;
    }

    public double getDamageAmount() {
        return damageAmount;
    }
}
