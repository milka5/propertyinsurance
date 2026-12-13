package propertyinsurance;

public class ConsoleOperationSimulator implements OperationSimulator {
    public ConsoleOperationSimulator() {
    }

    @Override
    public void simulatePayment(Payment payment) {
        System.out.println("Симуляція зовнішньої виплати: виплату "
                + payment.calculateAmount() + " грн зараховано лише в консолі.");
        payment.markSimulated();
    }
}
