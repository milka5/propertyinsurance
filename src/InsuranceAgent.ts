import type { Claim } from "./Claim";
import { DamageAssessment } from "./DamageAssessment";
import { InsuranceApplication } from "./InsuranceApplication";
import { InsurancePolicy } from "./InsurancePolicy";
import { Payment } from "./Payment";
import { PropertyExpert } from "./PropertyExpert";
import type { OperationSimulator } from "./OperationSimulator";

export class InsuranceAgent {
  constructor(private readonly operationSimulator: OperationSimulator) {}

  calculatePremium(application: InsuranceApplication | null): number {
    if (application === null
      || application.getStatus() !== "Submitted"
      || application.getProperty() === null
      || !application.getProperty().isValid()) {
      throw new Error("Тариф можна розрахувати лише для поданої дійсної заявки.");
    }

    application.markUnderReview();
    const assessment = new PropertyExpert().assessProperty(application.getProperty());
    application.markAssessed();
    const premium = assessment.getAmount() * 0.01;
    application.markPremiumCalculated();
    console.log(`Розрахований тариф: ${premium} грн.`);
    return premium;
  }

  createPolicy(application: InsuranceApplication | null): InsurancePolicy | null {
    if (application === null
      || application.getStatus() !== "PremiumCalculated"
      || application.getProperty() === null
      || !application.getProperty().isValid()) {
      console.log("Договір не створено: заявка ще не пройшла оцінку та розрахунок тарифу.");
      return null;
    }
    const policy = new InsurancePolicy(
      `POL-${application.getProperty().getId()}`,
      application.getCustomer(),
      application
    );
    policy.activate();
    if (!policy.isActive()) {
      return null;
    }
    application.accept();
    return policy;
  }

  processPayment(claim: Claim | null): Payment | null {
    if (claim === null) {
      console.log("Виплату не оформлено: страхова заява не подана.");
      return null;
    }
    const policy = claim.getPolicy();
    if (policy === null || !policy.isActive()) {
      console.log("Виплату не оформлено: поліс не активний.");
      return null;
    }
    if (claim.getStatus() !== "ClaimSubmitted") {
      console.log("Виплату не оформлено: страхова заява не подана.");
      return null;
    }

    const assessment = new PropertyExpert().assessDamage(claim);
    if (!(assessment instanceof DamageAssessment)) {
      return null;
    }
    const damage = assessment.getDamageAmount();
    if (!(damage > 0)) {
      claim.markZeroDamage();
      claim.markNoPayment();
      console.log("Нарахування виплати не проводиться: сума збитку не є додатною.");
      return null;
    }

    claim.approve();
    const payment = new Payment(claim, policy, damage);
    const amount = payment.calculateAmount();
    this.operationSimulator.simulatePayment(payment);
    claim.markPaymentAccrued();
    console.log(`Нараховано виплату: ${amount} грн.`);
    return payment;
  }

  updatePolicyStatus(policy: InsurancePolicy | null, status: string): boolean {
    if (policy === null) {
      console.log("Оновлення поліса неможливе: поліс не задано.");
      return false;
    }
    return policy.updateStatus(status);
  }
}
