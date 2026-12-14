import "reflect-metadata";
import Database from "better-sqlite3";
import { mkdirSync } from "node:fs";
import { dirname } from "node:path";
import { inject, injectable } from "tsyringe";
import { CreateResult, DeleteResult, UpdateResult, type PropertyPersistence } from "./PropertyPersistence";
import type { Property } from "./Property";
import type { PropertyRecord } from "./PropertyRecord";

export const DATABASE_PATH = Symbol.for("PropertyInsurance.DatabasePath");

const CREATE_TABLE = `
  CREATE TABLE IF NOT EXISTS properties (
    id TEXT PRIMARY KEY,
    description TEXT NOT NULL,
    declaredValue REAL NOT NULL
  )
`;

@injectable()
export class SqlitePropertyPersistence implements PropertyPersistence {
  private database: InstanceType<typeof Database> | null = null;

  constructor(@inject(DATABASE_PATH) private readonly databasePath: string) {}

  save(property: Property): void {
    if (!property.isValid()) {
      return;
    }
    const id = property.getId();
    const description = property.getDescription();
    if (id === null || description === null) {
      throw new Error("Не вдалося зберегти некоректне майно.");
    }
    const existing = this.findAll().some((record) => record.id === id);
    if (existing) {
      this.update(id, description, property.getDeclaredValue());
    } else {
      this.create(property);
    }
  }

  findAll(): PropertyRecord[] {
    try {
      const database = this.ensureTable();
      return database.prepare(
        "SELECT id, description, declaredValue FROM properties ORDER BY id ASC"
      ).all() as PropertyRecord[];
    } catch (error) {
      throw new Error("Не вдалося прочитати майно з бази SQLite.", { cause: error });
    }
  }

  create(property: Property): CreateResult {
    try {
      const database = this.ensureTable();
      database.prepare(
        "INSERT INTO properties (id, description, declaredValue) VALUES (?, ?, ?)"
      ).run(property.getId(), property.getDescription(), property.getDeclaredValue());
      return CreateResult.Created;
    } catch (error) {
      if (this.isDuplicate(error)) {
        return CreateResult.Duplicate;
      }
      throw new Error("Не вдалося створити майно у базі SQLite.", { cause: error });
    }
  }

  update(id: string, description: string, declaredValue: number): UpdateResult {
    try {
      const database = this.ensureTable();
      const changed = database.prepare(
        "UPDATE properties SET description = ?, declaredValue = ? WHERE id = ?"
      ).run(description, declaredValue, id).changes;
      return changed > 0 ? UpdateResult.Updated : UpdateResult.NotFound;
    } catch (error) {
      throw new Error("Не вдалося виправити майно у базі SQLite.", { cause: error });
    }
  }

  delete(id: string): DeleteResult {
    try {
      const database = this.ensureTable();
      const deleted = database.prepare(
        "DELETE FROM properties WHERE id = ?"
      ).run(id).changes;
      return deleted > 0 ? DeleteResult.Deleted : DeleteResult.NotFound;
    } catch (error) {
      throw new Error("Не вдалося видалити майно з бази SQLite.", { cause: error });
    }
  }

  private ensureTable(): InstanceType<typeof Database> {
    if (this.database === null) {
      mkdirSync(dirname(this.databasePath), { recursive: true });
      this.database = new Database(this.databasePath);
    }
    this.database.exec(CREATE_TABLE);
    return this.database;
  }

  private isDuplicate(error: unknown): boolean {
    if (typeof error !== "object" || error === null || !("code" in error)) {
      return false;
    }
    return error.code === "SQLITE_CONSTRAINT_PRIMARYKEY"
      || error.code === "SQLITE_CONSTRAINT_UNIQUE";
  }
}
