export abstract class Assessment {
  private amount = 0;

  protected constructor(private readonly id: string) {}

  getId(): string {
    return this.id;
  }

  getAmount(): number {
    return this.amount;
  }

  protected setAmount(amount: number): void {
    this.amount = amount;
  }

  abstract evaluate(): number;
}
