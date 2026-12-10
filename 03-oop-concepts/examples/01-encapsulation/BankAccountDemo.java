public class BankAccountDemo {
    public static void main(String[] args) {
        BankAccount account = new BankAccount("Asha", 100.00);
        account.deposit(25.00);
        account.withdraw(40.00);

        System.out.printf("%s's balance: %.2f%n", account.owner(), account.balance());
    }

    private static final class BankAccount {
        private final String owner;
        private double balance;

        private BankAccount(String owner, double openingBalance) {
            if (openingBalance < 0) {
                throw new IllegalArgumentException("Opening balance cannot be negative");
            }
            this.owner = owner;
            this.balance = openingBalance;
        }

        private void deposit(double amount) {
            requirePositive(amount);
            balance += amount;
        }

        private void withdraw(double amount) {
            requirePositive(amount);
            if (amount > balance) {
                throw new IllegalArgumentException("Insufficient funds");
            }
            balance -= amount;
        }

        private String owner() {
            return owner;
        }

        private double balance() {
            return balance;
        }

        private static void requirePositive(double amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be positive");
            }
        }
    }
}
