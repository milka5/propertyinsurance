import { describe, expect, it } from "vitest";
import { PropertyController } from "../src/PropertyController";
import { createFakePropertyPersistence } from "./fakePropertyPersistence";

describe("PropertyController", () => {
  it("validates and performs the complete CRUD contract through a fake service", () => {
    const fake = createFakePropertyPersistence();
    const controller = new PropertyController(fake.persistence);

    expect(controller.findAll()).toMatchObject({ kind: "SUCCESS", records: [] });
    expect(controller.create(" ", "Опис", 100).kind).toBe("INVALID");
    expect(controller.create("P-1", " Опис ", 100)).toMatchObject({
      kind: "CREATED",
      record: { id: "P-1", description: "Опис", declaredValue: 100 }
    });
    expect(controller.create("P-1", "Інший", 200).kind).toBe("DUPLICATE");
    expect(controller.update("P-1", " Новий опис ", 200)).toMatchObject({
      kind: "UPDATED",
      record: { id: "P-1", description: "Новий опис", declaredValue: 200 }
    });
    expect(controller.update("P-2", "Опис", 200).kind).toBe("NOT_FOUND");
    expect(controller.delete("P-1").kind).toBe("DELETED");
    expect(controller.delete("P-1").kind).toBe("NOT_FOUND");
  });

  it("translates storage failures consistently for every operation", () => {
    const fake = createFakePropertyPersistence();
    const controller = new PropertyController(fake.persistence);
    fake.setFailure(true);
    expect(controller.findAll().kind).toBe("STORAGE_ERROR");
    expect(controller.create("P-1", "Опис", 100).kind).toBe("STORAGE_ERROR");
    expect(controller.update("P-1", "Опис", 100).kind).toBe("STORAGE_ERROR");
    expect(controller.delete("P-1").kind).toBe("STORAGE_ERROR");
  });
});
