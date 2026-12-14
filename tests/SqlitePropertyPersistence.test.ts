import { existsSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { Property } from "../src/Property";
import {
  CreateResult,
  DeleteResult,
  UpdateResult
} from "../src/PropertyPersistence";
import { SqlitePropertyPersistence } from "../src/SqlitePropertyPersistence";

function createProperty(persistence: SqlitePropertyPersistence, id: string): Property {
  const property = new Property(persistence);
  property.initialize(id, `Майно ${id}`, 1000);
  return property;
}

describe("SqlitePropertyPersistence", () => {
  it("performs sorted CRUD, reports duplicate and missing records, and stays in memory", () => {
    const databasePath = resolve("data", "propertyinsurance.db");
    const databaseExistedBeforeTest = existsSync(databasePath);
    const persistence = new SqlitePropertyPersistence(":memory:");

    expect(persistence.findAll()).toEqual([]);
    expect(persistence.create(createProperty(persistence, "P-2"))).toBe(CreateResult.Created);
    expect(persistence.create(createProperty(persistence, "P-1"))).toBe(CreateResult.Created);
    expect(persistence.findAll()).toEqual([
      { id: "P-1", description: "Майно P-1", declaredValue: 1000 },
      { id: "P-2", description: "Майно P-2", declaredValue: 1000 }
    ]);

    expect(persistence.create(createProperty(persistence, "P-1"))).toBe(CreateResult.Duplicate);
    expect(persistence.findAll()).toHaveLength(2);
    expect(persistence.update("P-2", "Оновлений опис", 2500)).toBe(UpdateResult.Updated);
    expect(persistence.update("missing", "Немає запису", 10)).toBe(UpdateResult.NotFound);
    expect(persistence.findAll()[1]).toEqual({
      id: "P-2",
      description: "Оновлений опис",
      declaredValue: 2500
    });

    expect(persistence.delete("P-1")).toBe(DeleteResult.Deleted);
    expect(persistence.delete("P-1")).toBe(DeleteResult.NotFound);
    expect(persistence.findAll()).toEqual([
      { id: "P-2", description: "Оновлений опис", declaredValue: 2500 }
    ]);
    expect(existsSync(databasePath)).toBe(databaseExistedBeforeTest);
  });
});
