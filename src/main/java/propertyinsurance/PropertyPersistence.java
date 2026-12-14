package propertyinsurance;

import java.util.List;

/** Контракт предметної області для збереження та читання майна. */
public interface PropertyPersistence {
    void save(Property property);

    List<PropertyRecord> findAll();
}
