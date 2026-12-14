import type { Payment } from "./Payment";

export interface OperationSimulator {
  simulatePayment(payment: Payment): void;
}
