import { describe, expect, it } from "vitest";
import { PropertyController } from "../src/PropertyController";
import { PropertyView } from "../src/PropertyView";
import { createFakePropertyPersistence } from "./fakePropertyPersistence";

describe("PropertyView", () => {
  it("maps controller results to the established HTTP status codes", () => {
    const controller = new PropertyController(createFakePropertyPersistence().persistence);
    const view = new PropertyView();
    expect(view.from(controller.findAll()).status).toBe(200);
    expect(view.from(controller.create("P-1", "Опис", 100)).status).toBe(201);
    expect(view.from(controller.create("P-1", "Опис", 100)).status).toBe(409);
    expect(view.from(controller.update("P-1", "Опис", 100)).status).toBe(200);
    expect(view.from(controller.delete("P-1")).status).toBe(204);
    expect(view.from(controller.delete("missing")).status).toBe(404);
    expect(view.from(controller.create(" ", "Опис", 100)).status).toBe(400);
  });
});
