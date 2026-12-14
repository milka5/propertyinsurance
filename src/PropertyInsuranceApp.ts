import "reflect-metadata";
import { resolve } from "node:path";
import { container, inject, injectable } from "tsyringe";
import { Customer } from "./Customer";
import { ConsoleOperationSimulator } from "./ConsoleOperationSimulator";
import { HtmlPropertyPageGenerator } from "./HtmlPropertyPageGenerator";
import { InsuranceAgent } from "./InsuranceAgent";
import { InsurancePolicy } from "./InsurancePolicy";
import { PersistenceModule } from "./PersistenceModule";
import { Property } from "./Property";
import { SqlitePropertyPersistence } from "./SqlitePropertyPersistence";
import { WEB_SERVER, type WebServer } from "./WebServer";
import { WebServerModule } from "./WebServerModule";

@injectable()
export class PropertyInsuranceApp {
  constructor(@inject(WEB_SERVER) private readonly webServer: WebServer) {}

  start(): void {
    this.webServer.start();
  }

  stop(): void {
    this.webServer.stop();
  }

  run(databasePath: string, htmlPath: string): void {
    const persistence = new SqlitePropertyPersistence(resolve(databasePath));
    const customer = new Customer("CUST-001", "kyiv@example.ua");
    const validProperty = new Property(persistence);
    validProperty.initialize("PROP-001", "Квартира в Києві", 1_000_000);
    const application = customer.createInsuranceApplication(validProperty);

    application.submit();
    const agent = new InsuranceAgent(new ConsoleOperationSimulator());
    agent.calculatePremium(application);
    const policy = agent.createPolicy(application);
    if (policy === null) {
      return;
    }

    console.log("Активні поліси клієнта:");
    for (const activePolicy of customer.viewActivePolicies()) {
      console.log(`- ${activePolicy.getPolicyNumber()}, статус: ${activePolicy.getStatus()}`);
    }

    const positiveClaim = customer.submitClaim(
      policy,
      "Пошкодження квартири після повені",
      350_000
    );
    agent.processPayment(positiveClaim);

    const zeroClaim = customer.submitClaim(
      policy,
      "Претензія без підтверджених збитків",
      0
    );
    agent.processPayment(zeroClaim);

    const negativeClaim = customer.submitClaim(
      policy,
      "Некоректна від’ємна оцінка збитків",
      -100
    );
    agent.processPayment(negativeClaim);

    const invalidProperty = new Property(persistence);
    invalidProperty.initialize("PROP-002", "", 500_000);
    const rejectedApplication = customer.createInsuranceApplication(invalidProperty);
    rejectedApplication.submit();

    const inactiveClaim = customer.submitClaim(
      new InsurancePolicy("POL-INACTIVE", customer),
      "Заява за неактивним полісом",
      10_000
    );
    agent.processPayment(inactiveClaim);

    agent.updatePolicyStatus(policy, "Completed");
    agent.updatePolicyStatus(policy, "Active");

    let properties;
    try {
      if (validProperty.isValid()) {
        validProperty.save();
      }
      properties = validProperty.findAll();
    } catch (error) {
      const message = error instanceof Error ? error.message : String(error);
      console.error(`Помилка роботи з SQLite; генерацію HTML зупинено: ${message}`);
      return;
    }

    try {
      new HtmlPropertyPageGenerator().generate(properties, htmlPath);
    } catch (error) {
      const message = error instanceof Error ? error.message : String(error);
      console.error(`Не вдалося створити HTML-сторінку: ${message}`);
    }
  }
}

if (require.main === module) {
  new PersistenceModule().configure();
  new WebServerModule().configure();
  const application = container.resolve(PropertyInsuranceApp);
  application.start();
  process.on("SIGINT", () => application.stop());
  process.on("SIGTERM", () => application.stop());
}
