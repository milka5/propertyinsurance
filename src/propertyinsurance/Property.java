package propertyinsurance;

public class Property {
    private String id;
    private String description;
    private double declaredValue;

    public Property(String id, String description, double declaredValue) {
        this.id = id;
        this.description = description;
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
        return description != null
                && !description.trim().isEmpty()
                && declaredValue > 0;
    }
}
