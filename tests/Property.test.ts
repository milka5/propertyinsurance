import { describe, expect, it } from "vitest";
import { Property } from "../src/Property";
import { createFakePropertyPersistence } from "./fakePropertyPersistence";

describe("Property", () => {
  it("accepts only trimmed identifiers, descriptions, and finite positive values", () => {
    const property = new Property(createFakePropertyPersistence().persistence);
    property.initialize(" PROP-001 ", " Квартира ", 100);
    expect(property.isValid()).toBe(true);
    expect(property.getId()).toBe("PROP-001");
    expect(property.getDescription()).toBe("Квартира");

    for (const [id, description, value] of [
      [" ", "Опис", 100],
      ["PROP-001", "  ", 100],
      ["PROP-001", null, 100],
      ["PROP-001", "Опис", 0],
      ["PROP-001", "Опис", -1],
      ["PROP-001", "Опис", Number.NaN],
      ["PROP-001", "Опис", Number.POSITIVE_INFINITY]
    ] as const) {
      property.initialize(id, description, value);
      expect(property.isValid()).toBe(false);
    }
  });

  it("saves valid property only", () => {
    const fake = createFakePropertyPersistence();
    const property = new Property(fake.persistence);
    property.initialize("PROP-001", "Квартира", 100);
    property.save();
    property.initialize("PROP-002", "", 100);
    property.save();
    expect([...fake.records.keys()]).toEqual(["PROP-001"]);
  });
});
