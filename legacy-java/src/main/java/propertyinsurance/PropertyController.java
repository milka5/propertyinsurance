package propertyinsurance;

import com.google.inject.Inject;
import java.util.List;
import java.util.Objects;

/** Оркеструє предметні запити майна без SQL і вебзалежностей. */
public final class PropertyController {
    private final PropertyPersistence persistence;

    @Inject
    public PropertyController(PropertyPersistence persistence) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    public Result findAll() {
        try {
            return Result.success(persistence.findAll());
        } catch (RuntimeException exception) {
            return Result.storageError();
        }
    }

    public Result create(Property property) {
        if (property == null || !property.isValid()) {
            return Result.invalid();
        }
        try {
            PropertyPersistence.CreateResult result = persistence.create(property);
            if (result == PropertyPersistence.CreateResult.CREATED) {
                return Result.created(new PropertyRecord(
                        property.getId(), property.getDescription(), property.getDeclaredValue()));
            }
            if (result == PropertyPersistence.CreateResult.DUPLICATE) {
                return Result.duplicate();
            }
            return Result.storageError();
        } catch (RuntimeException exception) {
            return Result.storageError();
        }
    }

    public Result create(String id, String description, double declaredValue) {
        Property property = new Property(persistence);
        property.initialize(id, description, declaredValue);
        return create(property);
    }

    public Result update(String id, String description, double declaredValue) {
        String targetId = id == null ? null : id.trim();
        String targetDescription = description == null ? null : description.trim();
        Property property = new Property(persistence);
        property.initialize(targetId, targetDescription, declaredValue);
        if (!property.isValid()) {
            return Result.invalid();
        }
        try {
            PropertyPersistence.UpdateResult result = persistence.update(
                    targetId, property.getDescription(), property.getDeclaredValue());
            if (result == PropertyPersistence.UpdateResult.UPDATED) {
                return Result.updated(new PropertyRecord(
                        targetId, property.getDescription(), property.getDeclaredValue()));
            }
            if (result == PropertyPersistence.UpdateResult.NOT_FOUND) {
                return Result.notFound();
            }
            return Result.storageError();
        } catch (RuntimeException exception) {
            return Result.storageError();
        }
    }

    public Result delete(String id) {
        String targetId = id == null ? null : id.trim();
        if (targetId == null || targetId.isEmpty()) {
            return Result.invalid();
        }
        try {
            PropertyPersistence.DeleteResult result = persistence.delete(targetId);
            if (result == PropertyPersistence.DeleteResult.DELETED) {
                return Result.deleted();
            }
            if (result == PropertyPersistence.DeleteResult.NOT_FOUND) {
                return Result.notFound();
            }
            return Result.storageError();
        } catch (RuntimeException exception) {
            return Result.storageError();
        }
    }

    public enum Kind {
        SUCCESS,
        INVALID,
        DUPLICATE,
        NOT_FOUND,
        CREATED,
        UPDATED,
        DELETED,
        STORAGE_ERROR
    }

    public record Result(
            Kind kind,
            List<PropertyRecord> records,
            PropertyRecord record,
            String message) {
        public static Result success(List<PropertyRecord> records) {
            return new Result(Kind.SUCCESS, records, null, null);
        }
        public static Result invalid() {
            return new Result(Kind.INVALID, null, null,
                    "Невалідні дані майна.");
        }
        public static Result duplicate() {
            return new Result(Kind.DUPLICATE, null, null,
                    "Майно з указаним ідентифікатором уже існує.");
        }
        public static Result notFound() {
            return new Result(Kind.NOT_FOUND, null, null,
                    "Майно з указаним ідентифікатором не знайдено.");
        }
        public static Result created(PropertyRecord record) {
            return new Result(Kind.CREATED, null, record, null);
        }
        public static Result updated(PropertyRecord record) {
            return new Result(Kind.UPDATED, null, record, null);
        }
        public static Result deleted() {
            return new Result(Kind.DELETED, null, null, null);
        }
        public static Result storageError() {
            return new Result(Kind.STORAGE_ERROR, null, null,
                    "Не вдалося отримати доступ до сховища.");
        }
    }
}
