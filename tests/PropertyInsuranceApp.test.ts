import "reflect-metadata";
import { container } from "tsyringe";
import request from "supertest";
import { afterEach, describe, expect, it } from "vitest";
import { PropertyController } from "../src/PropertyController";
import {
  PROPERTY_PERSISTENCE,
  type PropertyPersistence
} from "../src/PropertyPersistence";
import {
  createPropertyApp,
  ExpressPropertyWebServer
} from "../src/ExpressPropertyWebServer";
import { PersistenceModule } from "../src/PersistenceModule";
import { PropertyInsuranceApp } from "../src/PropertyInsuranceApp";
import { PropertyView } from "../src/PropertyView";
import { WEB_SERVER } from "../src/WebServer";
import { WebServerModule } from "../src/WebServerModule";

describe("PropertyInsuranceApp composition", () => {
  afterEach(() => {
    container.reset();
  });

  it("wires SQLite memory persistence, Express routes, and application lifecycle via tsyringe", async () => {
    new PersistenceModule(":memory:").configure();
    new WebServerModule().configure();

    const application = container.resolve(PropertyInsuranceApp);
    const webServer = container.resolve(WEB_SERVER);
    const persistence = container.resolve(PROPERTY_PERSISTENCE) as PropertyPersistence;
    const app = createPropertyApp(
      container.resolve(PropertyController),
      container.resolve(PropertyView)
    );

    expect(application).toBeInstanceOf(PropertyInsuranceApp);
    expect(webServer).toBeInstanceOf(ExpressPropertyWebServer);
    expect(persistence.findAll()).toEqual([]);
    expect(await request(app).get("/api/propertyinsurance"))
      .toMatchObject({ status: 200, body: [] });

    const created = await request(app)
      .post("/api/propertyinsurance")
      .send({ id: "DI-1", description: "Будинок", declaredValue: 50000 });
    expect(created.status).toBe(201);
    expect(persistence.findAll()).toEqual([
      { id: "DI-1", description: "Будинок", declaredValue: 50000 }
    ]);

    container.reset();
    new PersistenceModule(":memory:").configure();
    const reopenedTestDatabase = container.resolve(PROPERTY_PERSISTENCE);
    expect(reopenedTestDatabase.findAll()).toEqual([]);
  });
});
