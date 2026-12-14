import type { Customer } from "./Customer";
import type { InsuranceApplication } from "./InsuranceApplication";

export class InsurancePolicy {
  private status = "WaitingForActivation";

  constructor(
    private readonly policyNumber: string,
    private readonly customer: Customer,
    private readonly application: InsuranceApplication | null = null
  ) {}

  activate(): void {
    if (this.status !== "WaitingForActivation") {
      return;
    }
    if (this.application === null || this.application.getStatus() !== "PremiumCalculated") {
      console.log("Поліс не активовано: тариф за заявкою ще не розраховано.");
      return;
    }
    this.status = "Active";
    console.log(`Поліс ${this.policyNumber} активовано.`);
    this.customer.addPolicy(this);
  }

  updateStatus(status: string): boolean {
    if (this.status === "Active"
      && (status === "Completed" || status === "Cancelled" || status === "Active")) {
      this.status = status;
      console.log(`Статус поліса ${this.policyNumber} змінено на ${status}.`);
      return true;
    }
    console.log(`Оновлення поліса ${this.policyNumber} у поточному стані ${this.status} неможливе.`);
    return false;
  }

  getPolicyNumber(): string {
    return this.policyNumber;
  }

  getStatus(): string {
    return this.status;
  }

  getCustomer(): Customer {
    return this.customer;
  }

  isActive(): boolean {
    return this.status === "Active";
  }
}
