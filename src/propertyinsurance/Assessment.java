package propertyinsurance;

public abstract class Assessment {
    private String id;
    private double amount;

    public Assessment(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    protected void setAmount(double amount) {
        this.amount = amount;
    }

    public abstract double evaluate();
}
