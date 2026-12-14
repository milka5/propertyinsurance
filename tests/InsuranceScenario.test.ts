import { afterEach, describe, expect, it, vi } from "vitest";
import { Customer } from "../src/Customer";
import { InsuranceAgent } from "../src/InsuranceAgent";
import { InsurancePolicy } from "../src/InsurancePolicy";
import { Property } from "../src/Property";
import { createFakePropertyPersistence } from "./fakePropertyPersistence";

describe("insurance workflow", () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("preserves application, policy, claim, payment, and status transitions", () => {
    vi.spyOn(console, "log").mockImplementation(() => undefined);
    const customer = new Customer("CUST-001", "kyiv@example.ua");
    const property = new Property(createFakePropertyPersistence().persistence);
    property.initialize("PROP-001", "Квартира в Києві", 1_000_000);
    const application = customer.createInsuranceApplication(property);
    application.submit();

    const simulatedPayments: string[] = [];
    const agent = new InsuranceAgent({
      simulatePayment(payment) {
        simulatedPayments.push(payment.getStatus());
        payment.markSimulated();
      }
    });
    expect(agent.calculatePremium(application)).toBe(10_000);
    const policy = agent.createPolicy(application);
    expect(policy?.getStatus()).toBe("Active");
    expect(application.getStatus()).toBe("Accepted");
    expect(customer.viewActivePolicies()).toEqual([policy]);

    const claim = customer.submitClaim(policy, "Пошкодження після повені", 350_000);
    const payment = agent.processPayment(claim);
    expect(payment?.getAmount()).toBe(350_000);
    expect(payment?.getStatus()).toBe("ConsoleSimulated");
    expect(claim.getStatus()).toBe("PaymentAccrued");
    expect(simulatedPayments).toEqual(["Accrued"]);

    const zeroClaim = customer.submitClaim(policy, "Без збитків", 0);
    expect(agent.processPayment(zeroClaim)).toBeNull();
    expect(zeroClaim.getStatus()).toBe("NoPayment");

    const negativeClaim = customer.submitClaim(policy, "Від'ємна оцінка", -100);
    expect(agent.processPayment(negativeClaim)).toBeNull();
    expect(negativeClaim.getStatus()).toBe("NoPayment");

    const invalidProperty = new Property(createFakePropertyPersistence().persistence);
    invalidProperty.initialize("PROP-002", "", 500_000);
    const rejectedApplication = customer.createInsuranceApplication(invalidProperty);
    rejectedApplication.submit();
    expect(rejectedApplication.getStatus()).toBe("Rejected");

    const inactivePolicy = new InsurancePolicy("POL-INACTIVE", customer);
    const rejectedClaim = customer.submitClaim(inactivePolicy, "Неактивний поліс", 100);
    expect(rejectedClaim.getStatus()).toBe("ClaimRejected");
    expect(agent.processPayment(rejectedClaim)).toBeNull();
    expect(agent.updatePolicyStatus(policy, "Completed")).toBe(true);
    expect(agent.updatePolicyStatus(policy, "Active")).toBe(false);
    expect(policy.getStatus()).toBe("Completed");
  });
});
