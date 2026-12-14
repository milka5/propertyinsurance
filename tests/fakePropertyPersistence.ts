import {
  CreateResult,
  DeleteResult,
  UpdateResult,
  type PropertyPersistence
} from "../src/PropertyPersistence";
import type { Property } from "../src/Property";
import type { PropertyRecord } from "../src/PropertyRecord";

export function createFakePropertyPersistence(): {
  persistence: PropertyPersistence;
  records: Map<string, PropertyRecord>;
  setFailure(value: boolean): void;
} {
  const records = new Map<string, PropertyRecord>();
  let shouldFail = false;

  function checkFailure(): void {
    if (shouldFail) {
      throw new Error("Помилка тестового сховища.");
    }
  }

  function asRecord(property: Property): PropertyRecord {
    const id = property.getId();
    const description = property.getDescription();
    if (id === null || description === null) {
      throw new Error("Майно невалідне.");
    }
    return { id, description, declaredValue: property.getDeclaredValue() };
  }

  return {
    persistence: {
      save(property) {
        const record = asRecord(property);
        records.set(record.id, record);
      },
      findAll() {
        checkFailure();
        return [...records.values()].sort((first, second) =>
          first.id < second.id ? -1 : first.id > second.id ? 1 : 0
        );
      },
      create(property) {
        checkFailure();
        const record = asRecord(property);
        if (records.has(record.id)) {
          return CreateResult.Duplicate;
        }
        records.set(record.id, record);
        return CreateResult.Created;
      },
      update(id, description, declaredValue) {
        checkFailure();
        if (!records.has(id)) {
          return UpdateResult.NotFound;
        }
        records.set(id, { id, description, declaredValue });
        return UpdateResult.Updated;
      },
      delete(id) {
        checkFailure();
        return records.delete(id) ? DeleteResult.Deleted : DeleteResult.NotFound;
      }
    },
    records,
    setFailure(value) {
      shouldFail = value;
    }
  };
}
