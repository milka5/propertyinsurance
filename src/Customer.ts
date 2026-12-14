import { Claim } from "./Claim";
import { InsuranceApplication } from "./InsuranceApplication";
import type { InsurancePolicy } from "./InsurancePolicy";
import type { Property } from "./Property";

export class Customer {
  private readonly properties: Property[] = [];
  private readonly applications: InsuranceApplication[] = [];
  private readonly claims: Claim[] = [];
  private readonly policies: InsurancePolicy[] = [];

  constructor(private readonly id: string, private readonly contactDetails: string) {}

  getId(): string {
    return this.id;
  }

  getContactDetails(): string {
    return this.contactDetails;
  }

  createInsuranceApplication(property: Property): InsuranceApplication {
    this.properties.push(property);
    const application = new InsuranceApplication(this, property);
    this.applications.push(application);
    return application;
  }

  submitClaim(policy: InsurancePolicy | null, description: string, damageAmount = 0): Claim {
    const claim = new Claim(policy, description, damageAmount);
    this.claims.push(claim);
    claim.submit();
    return claim;
  }

  viewActivePolicies(): InsurancePolicy[] {
    return this.policies.filter((policy) => policy.getStatus() === "Active");
  }

  addPolicy(policy: InsurancePolicy): void {
    this.policies.push(policy);
  }

  getApplications(): InsuranceApplication[] {
    return [...this.applications];
  }
}
