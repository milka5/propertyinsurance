import { container } from "tsyringe";
import { PropertyController } from "./PropertyController";
import { PropertyView } from "./PropertyView";
import { ExpressPropertyWebServer } from "./ExpressPropertyWebServer";
import { WEB_SERVER } from "./WebServer";

export class WebServerModule {
  configure(): void {
    container.registerSingleton(PropertyController, PropertyController);
    container.registerSingleton(PropertyView, PropertyView);
    container.registerSingleton(WEB_SERVER, ExpressPropertyWebServer);
  }
}
