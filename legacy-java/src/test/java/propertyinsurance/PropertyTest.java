package propertyinsurance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PropertyTest {
    @Test
    void acceptsOnlyPropertiesWithAnIdentifierDescriptionAndPositiveValue() {
        Property property = new Property(new RecordingPersistence());

        property.initialize("PROP-001", "Квартира", 100.0);
        assertTrue(property.isValid());

        property.initialize("PROP-001", "  ", 100.0);
        assertFalse(property.isValid());

        property.initialize("PROP-001", null, 100.0);
        assertFalse(property.isValid());

        property.initialize("PROP-001", "Квартира", 0.0);
        assertFalse(property.isValid());

        property.initialize(" ", "Квартира", 100.0);
        assertFalse(property.isValid());

        property.initialize(" PROP-001 ", " Квартира ", Double.NaN);
        assertFalse(property.isValid());
        property.initialize(" PROP-001 ", " Квартира ", Double.POSITIVE_INFINITY);
        assertFalse(property.isValid());

        property.initialize(" PROP-001 ", " Квартира ", 100.0);
        assertEquals("PROP-001", property.getId());
        assertEquals("Квартира", property.getDescription());
    }

    @Test
    void savesValidPropertyButSkipsInvalidProperty() {
        RecordingPersistence persistence = new RecordingPersistence();
        Property property = new Property(persistence);
        property.initialize("PROP-001", "Квартира", 100.0);
        property.save();

        property.initialize("PROP-002", "", 100.0);
        property.save();

        assertEquals(List.of("PROP-001"), persistence.savedIds);
    }

    private static final class RecordingPersistence implements PropertyPersistence {
        private final List<String> savedIds = new ArrayList<>();

        @Override
        public void save(Property property) {
            savedIds.add(property.getId());
        }

        @Override
        public List<PropertyRecord> findAll() {
            return List.of();
        }
    }
}
