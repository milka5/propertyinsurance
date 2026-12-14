import type { Claim } from "./Claim";
import type { InsurancePolicy } from "./InsurancePolicy";

export class Payment {
  private status = "NotAccrued";

  constructor(
    private readonly claim: Claim,
    private readonly policy: InsurancePolicy,
    private readonly amount: number
  ) {}

  calculateAmount(): number {
    this.status = "Accrued";
    return this.amount;
  }

  markSimulated(): void {
    this.status = "ConsoleSimulated";
  }

  getAmount(): number {
    return this.amount;
  }

  getStatus(): string {
    return this.status;
  }

  getClaim(): Claim {
    return this.claim;
  }

  getPolicy(): InsurancePolicy {
    return this.policy;
  }
}
