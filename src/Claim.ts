import type { InsurancePolicy } from "./InsurancePolicy";

export class Claim {
  private status = "Draft";

  constructor(
    private readonly policy: InsurancePolicy | null,
    private readonly description: string,
    private damageAmount = 0
  ) {}

  submit(): void {
    if (this.status !== "Draft") {
      return;
    }
    if (this.policy === null || !this.policy.isActive()) {
      this.status = "ClaimRejected";
      console.log("Прийняття страхової заяви відхилено: поліс не активний.");
    } else {
      this.status = "ClaimSubmitted";
      console.log("Страхова заява подана та очікує оцінки збитків.");
    }
  }

  approve(): void {
    if (this.status === "Assessing" && this.damageAmount > 0) {
      this.status = "Approved";
    }
  }

  markAssessing(): void {
    if (this.status === "ClaimSubmitted") {
      this.status = "Assessing";
    }
  }

  markZeroDamage(): void {
    if (this.status === "Assessing" && !(this.damageAmount > 0)) {
      this.status = "ZeroDamage";
    }
  }

  markNoPayment(): void {
    if (this.status === "ZeroDamage") {
      this.status = "NoPayment";
    }
  }

  markPaymentAccrued(): void {
    if (this.status === "Approved") {
      this.status = "PaymentAccrued";
    }
  }

  getDescription(): string {
    return this.description;
  }

  getStatus(): string {
    return this.status;
  }

  getPolicy(): InsurancePolicy | null {
    return this.policy;
  }

  getDamageAmount(): number {
    return this.damageAmount;
  }

  setDamageAmount(damageAmount: number): void {
    this.damageAmount = damageAmount;
  }
}
