import { Claim } from "./Claim";
import { DamageAssessment } from "./DamageAssessment";
import type { Property } from "./Property";
import { PropertyAssessment } from "./PropertyAssessment";

export class PropertyExpert {
  assessProperty(property: Property): PropertyAssessment {
    const assessment = new PropertyAssessment(property);
    console.log("Експерт оцінює майно та створює оцінку вартості.");
    assessment.evaluate();
    return assessment;
  }

  assessDamage(claim: Claim | null): DamageAssessment | null {
    if (claim === null || claim.getStatus() !== "ClaimSubmitted") {
      return null;
    }
    claim.markAssessing();
    if (claim.getStatus() !== "Assessing") {
      return null;
    }
    const assessment = new DamageAssessment(claim);
    console.log("Експерт оцінює збитки за страховою заявою.");
    assessment.evaluate();
    return assessment;
  }
}
