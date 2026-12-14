package propertyinsurance;

import java.util.List;

/** Контракт предметної області для збереження та читання майна. */
public interface PropertyPersistence {
    void save(Property property);
    List<PropertyRecord> findAll();
    default CreateResult create(Property property) {
        save(property);
        return CreateResult.CREATED;
    }
    default UpdateResult update(String id, String description, double declaredValue) {
        return UpdateResult.STORAGE_ERROR;
    }
    default DeleteResult delete(String id) {
        return DeleteResult.NOT_FOUND;
    }

    enum CreateResult {
        CREATED,
        DUPLICATE,
        STORAGE_ERROR
    }

    enum UpdateResult {
        UPDATED,
        NOT_FOUND,
        STORAGE_ERROR
    }

    enum DeleteResult {
        DELETED,
        NOT_FOUND,
        STORAGE_ERROR
    }
}
