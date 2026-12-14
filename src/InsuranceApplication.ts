import type { Customer } from "./Customer";
import type { Property } from "./Property";

export class InsuranceApplication {
  private status = "Draft";

  constructor(
    private readonly customer: Customer,
    private readonly property: Property
  ) {}

  submit(): void {
    if (this.property.isValid()) {
      this.status = "Submitted";
      console.log("Заявка подана та очікує перегляду.");
    } else {
      this.reject();
    }
  }

  reject(): void {
    this.status = "Rejected";
    console.log("Заявка відхилена: майно має неповні відомості.");
  }

  markUnderReview(): void {
    if (this.status === "Submitted") {
      this.status = "UnderReview";
    }
  }

  markAssessed(): void {
    if (this.status === "UnderReview") {
      this.status = "Assessed";
    }
  }

  markPremiumCalculated(): void {
    if (this.status === "Assessed") {
      this.status = "PremiumCalculated";
    }
  }

  accept(): void {
    if (this.status === "PremiumCalculated") {
      this.status = "Accepted";
    }
  }

  getStatus(): string {
    return this.status;
  }

  getCustomer(): Customer {
    return this.customer;
  }

  getProperty(): Property {
    return this.property;
  }
}
