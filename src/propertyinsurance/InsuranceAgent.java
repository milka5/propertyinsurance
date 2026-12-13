package propertyinsurance;

public class InsuranceAgent {
    private final OperationSimulator operationSimulator;

    public InsuranceAgent(OperationSimulator operationSimulator) {
        this.operationSimulator = operationSimulator;
    }

    public double calculatePremium(InsuranceApplication application) {
        if (application == null
                || !"Submitted".equals(application.getStatus())
                || application.getProperty() == null
                || !application.getProperty().isValid()) {
            throw new IllegalStateException(
                    "Тариф можна розрахувати лише для поданої дійсної заявки.");
        }

        application.markUnderReview();
        PropertyAssessment assessment =
                new PropertyExpert().assessProperty(application.getProperty());
        application.markAssessed();
        double premium = assessment.getAmount() * 0.01;
        application.markPremiumCalculated();
        System.out.println("Розрахований тариф: " + premium + " грн.");
        return premium;
    }

    public InsurancePolicy createPolicy(InsuranceApplication application) {
        if (application == null
                || !"PremiumCalculated".equals(application.getStatus())
                || application.getProperty() == null
                || !application.getProperty().isValid()) {
            System.out.println(
                    "Договір не створено: заявка ще не пройшла оцінку та розрахунок тарифу.");
            return null;
        }
        InsurancePolicy policy = new InsurancePolicy(
                "POL-" + application.getProperty().getId(),
                application.getCustomer(),
                application);
        policy.activate();
        if (!policy.isActive()) {
            return null;
        }
        application.accept();
        return policy;
    }

    public Payment processPayment(Claim claim) {
        if (claim == null) {
            System.out.println("Виплату не оформлено: страхова заява не подана.");
            return null;
        }
        if (claim.getPolicy() == null || !claim.getPolicy().isActive()) {
            System.out.println("Виплату не оформлено: поліс не активний.");
            return null;
        }
        if (!"ClaimSubmitted".equals(claim.getStatus())) {
            System.out.println("Виплату не оформлено: страхова заява не подана.");
            return null;
        }

        DamageAssessment assessment = new PropertyExpert().assessDamage(claim);
        double damage = assessment.getDamageAmount();
        if (!(damage > 0)) {
            claim.markZeroDamage();
            claim.markNoPayment();
            System.out.println("Нарахування виплати не проводиться: сума збитку не є додатною.");
            return null;
        }

        claim.approve();
        Payment payment = new Payment(claim, claim.getPolicy(), damage);
        double amount = payment.calculateAmount();
        operationSimulator.simulatePayment(payment);
        claim.markPaymentAccrued();
        System.out.println("Нараховано виплату: " + amount + " грн.");
        return payment;
    }

    public boolean updatePolicyStatus(InsurancePolicy policy, String status) {
        if (policy == null) {
            System.out.println("Оновлення поліса неможливе: поліс не задано.");
            return false;
        }
        return policy.updateStatus(status);
    }
}
