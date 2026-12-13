public class CustomExceptionDemo {
    public static void main(String[] args) {
        Account account = new Account(100);

        try {
            account.withdraw(150);
        } catch (InsufficientFundsException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private static class Account {
        private double balance;

        Account(double balance) {
            this.balance = balance;
        }

        void withdraw(double amount) throws InsufficientFundsException {
            if (amount <= 0) {
                throw new IllegalArgumentException("Withdrawal must be positive");
            }
            if (amount > balance) {
                throw new InsufficientFundsException(amount, balance);
            }
            balance -= amount;
        }
    }

    private static class InsufficientFundsException extends Exception {
        InsufficientFundsException(double requested, double available) {
            super("Requested " + requested + ", but only " + available + " is available");
        }
    }
}
