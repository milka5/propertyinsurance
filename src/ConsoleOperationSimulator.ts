import { Payment } from "./Payment";
import type { OperationSimulator } from "./OperationSimulator";

export class ConsoleOperationSimulator implements OperationSimulator {
  simulatePayment(payment: Payment): void {
    console.log(
      `Симуляція зовнішньої виплати: виплату ${payment.calculateAmount()} грн зараховано лише в консолі.`
    );
    payment.markSimulated();
  }
}
