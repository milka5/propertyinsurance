package propertyinsurance;

public class PropertyAssessment extends Assessment {
    private Property property;

    public PropertyAssessment(Property property) {
        super("PROP-" + property.getId());
        this.property = property;
    }

    public Property getProperty() {
        return property;
    }

    @Override
    public double evaluate() {
        double result = property.isValid() ? property.getDeclaredValue() : 0;
        setAmount(result);
        return result;
    }
}
