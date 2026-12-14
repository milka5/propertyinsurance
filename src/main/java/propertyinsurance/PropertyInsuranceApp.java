package propertyinsurance;

import com.google.inject.Guice;
import com.google.inject.Injector;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class PropertyInsuranceApp {
    public static void main(String[] args) {
        Injector injector = Guice.createInjector(
                new PersistenceModule(Path.of("target", "propertyinsurance.db")),
                new WebServerModule());
        WebServer server = injector.getInstance(WebServer.class);
        server.start();
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
    }

    static void run(Path databasePath, Path htmlPath) {
        Injector injector = Guice.createInjector(
                new PersistenceModule(databasePath));
        Customer customer = new Customer("CUST-001", "kyiv@example.ua");
        Property validProperty = injector.getInstance(Property.class);
        validProperty.initialize("PROP-001", "Квартира в Києві", 1000000);
        InsuranceApplication application =
                customer.createInsuranceApplication(validProperty);

        application.submit();
        InsuranceAgent agent = new InsuranceAgent(new ConsoleOperationSimulator());
        agent.calculatePremium(application);
        InsurancePolicy policy = agent.createPolicy(application);

        System.out.println("Активні поліси клієнта:");
        for (InsurancePolicy activePolicy : customer.viewActivePolicies()) {
            System.out.println("- " + activePolicy.getPolicyNumber()
                    + ", статус: " + activePolicy.getStatus());
        }

        Claim positiveClaim = customer.submitClaim(
                policy, "Пошкодження квартири після повені", 350000);
        agent.processPayment(positiveClaim);

        Claim zeroClaim = customer.submitClaim(
                policy, "Претензія без підтверджених збитків", 0);
        agent.processPayment(zeroClaim);

        Claim negativeClaim = customer.submitClaim(
                policy, "Некоректна від’ємна оцінка збитків", -100);
        agent.processPayment(negativeClaim);

        Property invalidProperty = injector.getInstance(Property.class);
        invalidProperty.initialize("PROP-002", "", 500000);
        InsuranceApplication rejectedApplication =
                customer.createInsuranceApplication(invalidProperty);
        rejectedApplication.submit();

        Claim rejectedClaim = customer.submitClaim(
                new InsurancePolicy("POL-INACTIVE", customer),
                "Заява за неактивним полісом", 10000);
        agent.processPayment(rejectedClaim);

        agent.updatePolicyStatus(policy, "Completed");
        agent.updatePolicyStatus(policy, "Active");

        List<PropertyRecord> properties;
        try {
            if (validProperty.isValid()) {
                validProperty.save();
            }
            properties = validProperty.findAll();
        } catch (RuntimeException exception) {
            System.err.println(
                    "Помилка роботи з SQLite; генерацію HTML зупинено: "
                            + exception.getMessage());
            return;
        }

        try {
            new HtmlPropertyPageGenerator().generate(properties, htmlPath);
        } catch (IOException exception) {
            System.err.println(
                    "Не вдалося створити HTML-сторінку: "
                            + exception.getMessage());
        }
    }
}
