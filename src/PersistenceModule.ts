import { mkdirSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { container } from "tsyringe";
import { PROPERTY_PERSISTENCE } from "./PropertyPersistence";
import { DATABASE_PATH, SqlitePropertyPersistence } from "./SqlitePropertyPersistence";

export class PersistenceModule {
  constructor(private readonly databasePath = resolve("data", "propertyinsurance.db")) {}

  configure(): void {
    const databasePath = this.databasePath === ":memory:"
      ? this.databasePath
      : resolve(this.databasePath);
    if (databasePath !== ":memory:") {
      mkdirSync(dirname(databasePath), { recursive: true });
    }
    container.registerInstance(DATABASE_PATH, databasePath);
    container.registerSingleton(PROPERTY_PERSISTENCE, SqlitePropertyPersistence);
  }
}
