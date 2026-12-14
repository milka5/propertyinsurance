package propertyinsurance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class PropertyControllerTest {
    @Test
    void validatesCreatesUpdatesAndDeletesThroughPersistenceContract() {
        RecordingPersistence persistence = new RecordingPersistence();
        PropertyController controller = new PropertyController(persistence);

        assertEquals(PropertyController.Kind.INVALID,
                controller.create(" ", "Опис", 100).kind());
        assertEquals(PropertyController.Kind.CREATED,
                controller.create("P-1", "Опис", 100).kind());
        assertEquals(PropertyController.Kind.DUPLICATE,
                controller.create("P-1", "Опис", 100).kind());
        assertEquals(PropertyController.Kind.UPDATED,
                controller.update("P-1", "Новий опис", 200).kind());
        assertEquals(PropertyController.Kind.NOT_FOUND,
                controller.update("P-2", "Новий опис", 200).kind());
        assertEquals(PropertyController.Kind.DELETED,
                controller.delete("P-1").kind());
    }

    private static final class RecordingPersistence implements PropertyPersistence {
        private final java.util.Map<String, PropertyRecord> records =
                new java.util.LinkedHashMap<>();

        @Override
        public void save(Property property) {
        }

        @Override
        public List<PropertyRecord> findAll() {
            return List.copyOf(records.values());
        }

        @Override
        public CreateResult create(Property property) {
            if (records.containsKey(property.getId())) {
                return CreateResult.DUPLICATE;
            }
            records.put(property.getId(), new PropertyRecord(
                    property.getId(), property.getDescription(), property.getDeclaredValue()));
            return CreateResult.CREATED;
        }

        @Override
        public UpdateResult update(String id, String description, double declaredValue) {
            PropertyRecord record = records.get(id);
            if (record == null) {
                return UpdateResult.NOT_FOUND;
            }
            records.put(id, new PropertyRecord(id, description, declaredValue));
            return UpdateResult.UPDATED;
        }

        @Override
        public DeleteResult delete(String id) {
            return records.remove(id) == null
                    ? DeleteResult.NOT_FOUND
                    : DeleteResult.DELETED;
        }
    }
}
