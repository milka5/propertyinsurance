import request from "supertest";
import { describe, expect, it } from "vitest";
import { PropertyController } from "../src/PropertyController";
import { createPropertyApp } from "../src/ExpressPropertyWebServer";
import { PropertyView } from "../src/PropertyView";
import { createFakePropertyPersistence } from "./fakePropertyPersistence";

describe("Express property routes", () => {
  it("serves unchanged static assets and preserves CRUD routes and responses", async () => {
    const controller = new PropertyController(createFakePropertyPersistence().persistence);
    const app = createPropertyApp(controller, new PropertyView());

    const home = await request(app).get("/");
    expect(home.status).toBe(200);
    expect(home.text).toContain("Страхування майна");
    expect((await request(app).get("/styles.css")).status).toBe(200);
    expect((await request(app).get("/app.js")).status).toBe(200);

    expect(await request(app).get("/api/propertyinsurance"))
      .toMatchObject({ status: 200, body: [] });
    const created = await request(app)
      .post("/api/propertyinsurance")
      .send({ id: "P-1", description: "Квартира", declaredValue: 1000 });
    expect(created.status).toBe(201);
    expect(created.body).toEqual({ id: "P-1", description: "Квартира", declaredValue: 1000 });

    expect((await request(app)
      .post("/api/propertyinsurance")
      .send({ id: "P-1", description: "Інший", declaredValue: 2000 })).status).toBe(409);
    expect((await request(app)
      .post("/api/propertyinsurance")
      .send({ id: " ", description: "Опис", declaredValue: 100 })).status).toBe(400);

    const updated = await request(app)
      .patch("/api/propertyinsurance/P-1")
      .send({ id: "IGNORED", description: "Новий опис", declaredValue: 1500 });
    expect(updated.status).toBe(200);
    expect(updated.body).toEqual({ id: "P-1", description: "Новий опис", declaredValue: 1500 });
    const putUpdated = await request(app)
      .put("/api/propertyinsurance/P-1")
      .send({ description: "Оновлено через PUT", declaredValue: 1750 });
    expect(putUpdated.status).toBe(200);
    expect(putUpdated.body).toEqual({
      id: "P-1",
      description: "Оновлено через PUT",
      declaredValue: 1750
    });
    expect((await request(app).put("/api/propertyinsurance/missing")
      .send({ description: "Опис", declaredValue: 100 })).status).toBe(404);

    expect((await request(app).delete("/api/propertyinsurance/P-1")).status).toBe(204);
    expect((await request(app).delete("/api/propertyinsurance/P-1")).status).toBe(404);
  });

  it("returns a JSON storage error and rejects non-numeric values", async () => {
    const fake = createFakePropertyPersistence();
    const app = createPropertyApp(new PropertyController(fake.persistence), new PropertyView());
    const invalid = await request(app)
      .post("/api/propertyinsurance")
      .send({ id: "P-1", description: "Опис", declaredValue: "100" });
    expect(invalid.status).toBe(400);

    fake.setFailure(true);
    const failure = await request(app).get("/api/propertyinsurance");
    expect(failure.status).toBe(500);
    expect(failure.body).toEqual({ error: "Не вдалося отримати доступ до сховища." });
  });
});
