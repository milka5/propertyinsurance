package propertyinsurance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.inject.Guice;
import com.google.inject.Injector;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SqlitePropertyPersistenceTest {
    @TempDir
    Path temporaryDirectory;

    private Injector injector;

    @BeforeEach
    void setUp() {
        injector = Guice.createInjector(
                new PersistenceModule(temporaryDirectory.resolve("properties.db")));
    }

    @Test
    void persistsRecordsInIdOrderAndUpdatesAnExistingId() {
        Property zulu = newProperty("PROP-002", "Будинок", 200.0);
        Property alpha = newProperty("PROP-001", "Квартира", 100.0);
        zulu.save();
        alpha.save();

        zulu.initialize("PROP-002", "Оновлений будинок", 250.5);
        zulu.save();

        List<PropertyRecord> records = alpha.findAll();
        assertEquals(2, records.size());
        assertEquals("PROP-001", records.get(0).id());
        assertEquals("Квартира", records.get(0).description());
        assertEquals("PROP-002", records.get(1).id());
        assertEquals("Оновлений будинок", records.get(1).description());
        assertEquals(250.5, records.get(1).declaredValue());
    }

    @Test
    void createsAnEmptyDatabaseWithoutRecords() {
        Property property = injector.getInstance(Property.class);

        assertTrue(property.findAll().isEmpty());
        assertTrue(java.nio.file.Files.exists(
                temporaryDirectory.resolve("properties.db")));
    }

    @Test
    void doesNotPersistInvalidProperties() {
        Property property = newProperty("PROP-003", " ", 100.0);
        property.save();

        assertTrue(property.findAll().isEmpty());
    }

    private Property newProperty(String id, String description, double value) {
        Property property = injector.getInstance(Property.class);
        property.initialize(id, description, value);
        return property;
    }
}
