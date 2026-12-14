import { Assessment } from "./Assessment";
import { Claim } from "./Claim";

export class DamageAssessment extends Assessment {
  private damageAmount = 0;

  constructor(private readonly claim: Claim) {
    super(`DAMAGE-${claim.getPolicy()?.getPolicyNumber()}`);
  }

  getClaim(): Claim {
    return this.claim;
  }

  evaluate(): number {
    this.damageAmount = this.claim.getDamageAmount();
    this.setAmount(this.damageAmount);
    return this.damageAmount;
  }

  getDamageAmount(): number {
    return this.damageAmount;
  }
}
