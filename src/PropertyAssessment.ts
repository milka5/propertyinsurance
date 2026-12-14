import { Assessment } from "./Assessment";
import type { Property } from "./Property";

export class PropertyAssessment extends Assessment {
  constructor(private readonly property: Property) {
    super(`PROP-${property.getId()}`);
  }

  getProperty(): Property {
    return this.property;
  }

  evaluate(): number {
    const result = this.property.isValid() ? this.property.getDeclaredValue() : 0;
    this.setAmount(result);
    return result;
  }
}
