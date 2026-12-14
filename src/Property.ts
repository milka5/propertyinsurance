import "reflect-metadata";
import { inject, injectable } from "tsyringe";
import { PROPERTY_PERSISTENCE, type PropertyPersistence } from "./PropertyPersistence";
import type { PropertyRecord } from "./PropertyRecord";

@injectable()
export class Property {
  private id: string | null = null;
  private description: string | null = null;
  private declaredValue = 0;

  constructor(
    @inject(PROPERTY_PERSISTENCE) private readonly persistence: PropertyPersistence
  ) {}

  initialize(id: string | null, description: string | null, declaredValue: number): void {
    this.id = id === null ? null : id.trim();
    this.description = description === null ? null : description.trim();
    this.declaredValue = declaredValue;
  }

  getId(): string | null {
    return this.id;
  }

  getDescription(): string | null {
    return this.description;
  }

  getDeclaredValue(): number {
    return this.declaredValue;
  }

  isValid(): boolean {
    return this.id !== null
      && this.id.trim().length > 0
      && this.description !== null
      && this.description.trim().length > 0
      && Number.isFinite(this.declaredValue)
      && this.declaredValue > 0;
  }

  save(): void {
    if (this.isValid()) {
      this.persistence.save(this);
    }
  }

  findAll(): PropertyRecord[] {
    return this.persistence.findAll();
  }
}
