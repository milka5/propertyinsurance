import type { InjectionToken } from "tsyringe";
import type { Property } from "./Property";
import type { PropertyRecord } from "./PropertyRecord";

export enum CreateResult {
  Created = "CREATED",
  Duplicate = "DUPLICATE",
  StorageError = "STORAGE_ERROR"
}

export enum UpdateResult {
  Updated = "UPDATED",
  NotFound = "NOT_FOUND",
  StorageError = "STORAGE_ERROR"
}

export enum DeleteResult {
  Deleted = "DELETED",
  NotFound = "NOT_FOUND",
  StorageError = "STORAGE_ERROR"
}

export interface PropertyPersistence {
  save(property: Property): void;
  findAll(): PropertyRecord[];
  create(property: Property): CreateResult;
  update(id: string, description: string, declaredValue: number): UpdateResult;
  delete(id: string): DeleteResult;
}

export const PROPERTY_PERSISTENCE =
  Symbol.for("PropertyInsurance.PropertyPersistence") as InjectionToken<PropertyPersistence>;
