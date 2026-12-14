import { injectable } from "tsyringe";
import type { PropertyResult } from "./PropertyController";

export interface HttpResponse {
  status: number;
  body: unknown;
}

@injectable()
export class PropertyView {
  from(result: PropertyResult): HttpResponse {
    switch (result.kind) {
      case "SUCCESS":
        return { status: 200, body: result.records };
      case "INVALID":
        return { status: 400, body: { error: result.message } };
      case "DUPLICATE":
        return { status: 409, body: { error: result.message } };
      case "NOT_FOUND":
        return { status: 404, body: { error: result.message } };
      case "CREATED":
        return { status: 201, body: result.record };
      case "UPDATED":
        return { status: 200, body: result.record };
      case "DELETED":
        return { status: 204, body: null };
      case "STORAGE_ERROR":
        return { status: 500, body: { error: result.message } };
    }
  }
}
