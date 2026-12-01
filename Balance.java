public class Balance {
    private int money;

    Balance(int start) { money = start; }

    int get() { return money; }

    void deposit(int amount) {
        if (amount > 0) money += amount;
    }

    // Throws if the amount is invalid or the player can't afford it.
    void withdraw(int amount) throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Amount must be positive.");
        if (amount > money) {
            throw new InsufficientFundsException("You only have $" + money + " but need $" + amount + ".");
        }
        money -= amount;
    }
}