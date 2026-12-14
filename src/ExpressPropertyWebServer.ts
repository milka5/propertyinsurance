import "reflect-metadata";
import express, { type Express, type Response } from "express";
import { Server } from "node:http";
import { resolve } from "node:path";
import { inject, injectable } from "tsyringe";
import { PropertyController } from "./PropertyController";
import { PropertyView, type HttpResponse } from "./PropertyView";
import { WEB_SERVER, type WebServer } from "./WebServer";

function isObject(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function text(body: unknown, field: string): string | null {
  if (!isObject(body) || body[field] === undefined || body[field] === null) {
    return null;
  }
  const value = body[field];
  if (typeof value === "string" || typeof value === "number" || typeof value === "boolean") {
    return String(value);
  }
  return "";
}

function decimal(body: unknown, field: string): number {
  if (!isObject(body) || body[field] === undefined || body[field] === null) {
    return Number.NaN;
  }
  const value = body[field];
  return typeof value === "number" ? value : Number.NaN;
}

function send(response: Response, result: HttpResponse): void {
  response.status(result.status);
  if (result.body !== null) {
    response.json(result.body);
  } else {
    response.end();
  }
}

export function createPropertyApp(controller: PropertyController, view: PropertyView): Express {
  const app = express();
  const staticDirectory = resolve(
    __dirname,
    "..",
    "legacy-java",
    "src",
    "main",
    "resources",
    "public"
  );
  app.use(express.json());
  app.use(express.static(staticDirectory));

  app.get("/api/propertyinsurance", (_request, response) => {
    send(response, view.from(controller.findAll()));
  });
  app.post("/api/propertyinsurance", (request, response) => {
    send(response, view.from(controller.create(
      text(request.body, "id"),
      text(request.body, "description"),
      decimal(request.body, "declaredValue")
    )));
  });
  const update = (request: express.Request, response: Response): void => {
    const routeId = request.params.id;
    send(response, view.from(controller.update(
      Array.isArray(routeId) ? routeId[0] ?? null : routeId,
      text(request.body, "description"),
      decimal(request.body, "declaredValue")
    )));
  };
  app.put("/api/propertyinsurance/:id", update);
  app.patch("/api/propertyinsurance/:id", update);
  app.delete("/api/propertyinsurance/:id", (request, response) => {
    const routeId = request.params.id;
    send(response, view.from(controller.delete(
      Array.isArray(routeId) ? routeId[0] ?? null : routeId
    )));
  });
  return app;
}

@injectable()
export class ExpressPropertyWebServer implements WebServer {
  private server: Server | null = null;
  private readonly app: Express;

  constructor(
    @inject(PropertyController) controller: PropertyController,
    @inject(PropertyView) view: PropertyView
  ) {
    this.app = createPropertyApp(controller, view);
  }

  start(): void {
    this.server = this.app.listen(8080);
  }

  stop(): void {
    this.server?.close();
    this.server = null;
  }
}
