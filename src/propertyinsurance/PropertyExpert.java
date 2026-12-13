package propertyinsurance;

public class PropertyExpert {
    public PropertyExpert() {
    }

    public PropertyAssessment assessProperty(Property property) {
        PropertyAssessment assessment = new PropertyAssessment(property);
        System.out.println("Експерт оцінює майно та створює оцінку вартості.");
        assessment.evaluate();
        return assessment;
    }

    public DamageAssessment assessDamage(Claim claim) {
        if (claim == null || !"ClaimSubmitted".equals(claim.getStatus())) {
            return null;
        }
        claim.markAssessing();
        if (!"Assessing".equals(claim.getStatus())) {
            return null;
        }
        DamageAssessment assessment = new DamageAssessment(claim);
        System.out.println("Експерт оцінює збитки за страховою заявою.");
        assessment.evaluate();
        return assessment;
    }
}
