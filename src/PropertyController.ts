import "reflect-metadata";
import { inject, injectable } from "tsyringe";
import { PROPERTY_PERSISTENCE, CreateResult, DeleteResult, UpdateResult, type PropertyPersistence } from "./PropertyPersistence";
import { Property } from "./Property";
import type { PropertyRecord } from "./PropertyRecord";

export type PropertyResultKind =
  | "SUCCESS"
  | "INVALID"
  | "DUPLICATE"
  | "NOT_FOUND"
  | "CREATED"
  | "UPDATED"
  | "DELETED"
  | "STORAGE_ERROR";

export interface PropertyResult {
  kind: PropertyResultKind;
  records: PropertyRecord[] | null;
  record: PropertyRecord | null;
  message: string | null;
}

function result(
  kind: PropertyResultKind,
  records: PropertyRecord[] | null = null,
  record: PropertyRecord | null = null,
  message: string | null = null
): PropertyResult {
  return { kind, records, record, message };
}

@injectable()
export class PropertyController {
  constructor(
    @inject(PROPERTY_PERSISTENCE) private readonly persistence: PropertyPersistence
  ) {}

  findAll(): PropertyResult {
    try {
      return result("SUCCESS", this.persistence.findAll());
    } catch {
      return this.storageError();
    }
  }

  create(property: Property): PropertyResult;
  create(id: string | null, description: string | null, declaredValue: number): PropertyResult;
  create(
    propertyOrId: Property | string | null,
    description?: string | null,
    declaredValue?: number
  ): PropertyResult {
    const property = propertyOrId instanceof Property
      ? propertyOrId
      : this.createProperty(propertyOrId, description ?? null, declaredValue ?? Number.NaN);
    if (!property.isValid()) {
      return result("INVALID", null, null, "Невалідні дані майна.");
    }
    try {
      const createResult = this.persistence.create(property);
      if (createResult === CreateResult.Created) {
        return result("CREATED", null, this.toRecord(property));
      }
      if (createResult === CreateResult.Duplicate) {
        return result("DUPLICATE", null, null, "Майно з указаним ідентифікатором уже існує.");
      }
      return this.storageError();
    } catch {
      return this.storageError();
    }
  }

  update(id: string | null, description: string | null, declaredValue: number): PropertyResult {
    const property = this.createProperty(id, description, declaredValue);
    if (!property.isValid()) {
      return result("INVALID", null, null, "Невалідні дані майна.");
    }
    const targetId = property.getId();
    const propertyDescription = property.getDescription();
    if (targetId === null || propertyDescription === null) {
      return result("INVALID", null, null, "Невалідні дані майна.");
    }
    try {
      const updateResult = this.persistence.update(
        targetId,
        propertyDescription,
        property.getDeclaredValue()
      );
      if (updateResult === UpdateResult.Updated) {
        return result("UPDATED", null, this.toRecord(property));
      }
      if (updateResult === UpdateResult.NotFound) {
        return this.notFound();
      }
      return this.storageError();
    } catch {
      return this.storageError();
    }
  }

  delete(id: string | null): PropertyResult {
    const targetId = id === null ? null : id.trim();
    if (targetId === null || targetId.length === 0) {
      return result("INVALID", null, null, "Невалідні дані майна.");
    }
    try {
      const deleteResult = this.persistence.delete(targetId);
      if (deleteResult === DeleteResult.Deleted) {
        return result("DELETED");
      }
      if (deleteResult === DeleteResult.NotFound) {
        return this.notFound();
      }
      return this.storageError();
    } catch {
      return this.storageError();
    }
  }

  private createProperty(
    id: string | null,
    description: string | null,
    declaredValue: number
  ): Property {
    const property = new Property(this.persistence);
    property.initialize(id, description, declaredValue);
    return property;
  }

  private toRecord(property: Property): PropertyRecord {
    const id = property.getId();
    const description = property.getDescription();
    if (id === null || description === null) {
      throw new Error("Неможливо сформувати запис із некоректного майна.");
    }
    return {
      id,
      description,
      declaredValue: property.getDeclaredValue()
    };
  }

  private notFound(): PropertyResult {
    return result("NOT_FOUND", null, null, "Майно з указаним ідентифікатором не знайдено.");
  }

  private storageError(): PropertyResult {
    return result("STORAGE_ERROR", null, null, "Не вдалося отримати доступ до сховища.");
  }
}
