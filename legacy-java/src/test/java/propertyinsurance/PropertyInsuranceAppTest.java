package propertyinsurance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.inject.Guice;
import com.google.inject.Injector;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PropertyInsuranceAppTest {
    @Test
    void guiceBindsPersistenceAndWebServerForMvcStartup() {
        com.google.inject.Injector injector = Guice.createInjector(
                new PersistenceModule(temporaryDirectory.resolve("mvc.db")),
                new WebServerModule());
        assertTrue(injector.getInstance(PropertyPersistence.class)
                instanceof SqlitePropertyPersistence);
        assertTrue(injector.getInstance(WebServer.class)
                instanceof JavalinPropertyWebServer);
    }
    private static final String ORIGINAL_DEMO_OUTPUT = String.join(
            "\n",
            "Заявка подана та очікує перегляду.",
            "Експерт оцінює майно та створює оцінку вартості.",
            "Розрахований тариф: 10000.0 грн.",
            "Поліс POL-PROP-001 активовано.",
            "Активні поліси клієнта:",
            "- POL-PROP-001, статус: Active",
            "Страхова заява подана та очікує оцінки збитків.",
            "Експерт оцінює збитки за страховою заявою.",
            "Симуляція зовнішньої виплати: виплату 350000.0 грн зараховано лише в консолі.",
            "Нараховано виплату: 350000.0 грн.",
            "Страхова заява подана та очікує оцінки збитків.",
            "Експерт оцінює збитки за страховою заявою.",
            "Нарахування виплати не проводиться: сума збитку не є додатною.",
            "Страхова заява подана та очікує оцінки збитків.",
            "Експерт оцінює збитки за страховою заявою.",
            "Нарахування виплати не проводиться: сума збитку не є додатною.",
            "Заявка відхилена: майно має неповні відомості.",
            "Прийняття страхової заяви відхилено: поліс не активний.",
            "Виплату не оформлено: поліс не активний.",
            "Статус поліса POL-PROP-001 змінено на Completed.",
            "Оновлення поліса POL-PROP-001 у поточному стані Completed неможливе.",
            "");

    @TempDir
    Path temporaryDirectory;

    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;
    private final ByteArrayOutputStream standardOutput = new ByteArrayOutputStream();
    private final ByteArrayOutputStream standardError = new ByteArrayOutputStream();

    @AfterEach
    void restoreConsole() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    void runsExistingDemoAndWritesOnlyValidProperty() throws Exception {
        redirectConsole();
        Path database = temporaryDirectory.resolve("propertyinsurance.db");
        Path html = temporaryDirectory.resolve("propertyinsurance.html");

        PropertyInsuranceApp.run(database, html);

        assertEquals(ORIGINAL_DEMO_OUTPUT, normalize(standardOutput));
        assertEquals("", standardError.toString(StandardCharsets.UTF_8));
        assertTrue(Files.exists(database));
        assertTrue(Files.exists(html));

        Injector injector = Guice.createInjector(new PersistenceModule(database));
        Property reader = injector.getInstance(Property.class);
        List<PropertyRecord> properties = reader.findAll();
        assertEquals(1, properties.size());
        assertEquals("PROP-001", properties.get(0).id());
        assertFalse(properties.stream().anyMatch(
                property -> "PROP-002".equals(property.id())));
    }

    @Test
    void stopsHtmlGenerationWhenSqliteCannotBeOpened() throws Exception {
        redirectConsole();
        Path databaseDirectory = temporaryDirectory.resolve("not-a-database");
        Files.createDirectory(databaseDirectory);
        Path html = temporaryDirectory.resolve("propertyinsurance.html");

        PropertyInsuranceApp.run(databaseDirectory, html);

        assertEquals(ORIGINAL_DEMO_OUTPUT, normalize(standardOutput));
        assertTrue(standardError.toString(StandardCharsets.UTF_8)
                .contains("Помилка роботи з SQLite; генерацію HTML зупинено:"));
        assertFalse(Files.exists(html));
    }

    @Test
    void repeatedRunsUpdateDemoPropertyAndPreserveEarlierRecords() throws Exception {
        redirectConsole();
        Path database = temporaryDirectory.resolve("propertyinsurance.db");
        Path html = temporaryDirectory.resolve("propertyinsurance.html");

        Property seededProperty = Guice.createInjector(
                        new PersistenceModule(database))
                .getInstance(Property.class);
        seededProperty.initialize("PROP-000", "Збережений раніше запис", 50.0);
        seededProperty.save();

        PropertyInsuranceApp.run(database, html);
        PropertyInsuranceApp.run(database, html);

        assertEquals(ORIGINAL_DEMO_OUTPUT + ORIGINAL_DEMO_OUTPUT, normalize(standardOutput));
        List<PropertyRecord> properties = Guice.createInjector(
                        new PersistenceModule(database))
                .getInstance(Property.class)
                .findAll();
        assertEquals(2, properties.size());
        assertEquals("PROP-000", properties.get(0).id());
        assertEquals("Збережений раніше запис", properties.get(0).description());
        assertEquals("PROP-001", properties.get(1).id());
        assertEquals("Квартира в Києві", properties.get(1).description());
        assertTrue(Files.readString(html).contains("Квартира в Києві"));
    }

    private void redirectConsole() throws Exception {
        System.setOut(new PrintStream(standardOutput, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(standardError, true, StandardCharsets.UTF_8));
    }

    private String normalize(ByteArrayOutputStream output) {
        return output.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
