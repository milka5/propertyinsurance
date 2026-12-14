import type { InjectionToken } from "tsyringe";

export interface WebServer {
  start(): void;
  stop(): void;
}

export const WEB_SERVER =
  Symbol.for("PropertyInsurance.WebServer") as InjectionToken<WebServer>;
