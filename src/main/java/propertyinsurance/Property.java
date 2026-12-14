package propertyinsurance;

import com.google.inject.Inject;
import java.util.List;
import java.util.Objects;

public class Property {
    private String id;
    private String description;
    private double declaredValue;
    private final PropertyPersistence persistence;

    @Inject
    public Property(PropertyPersistence persistence) {
        this.persistence = Objects.requireNonNull(persistence);
    }

    public void initialize(String id, String description, double declaredValue) {
        this.id = id == null ? null : id.trim();
        this.description = description == null ? null : description.trim();
        this.declaredValue = declaredValue;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public double getDeclaredValue() {
        return declaredValue;
    }

    public boolean isValid() {
        return id != null
                && !id.trim().isEmpty()
                && description != null
                && !description.trim().isEmpty()
                && Double.isFinite(declaredValue)
                && declaredValue > 0;
    }

    public void save() {
        if (isValid()) {
            persistence.save(this);
        }
    }

    public List<PropertyRecord> findAll() {
        return persistence.findAll();
    }
}
