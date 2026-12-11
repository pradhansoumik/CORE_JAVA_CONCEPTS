public class InterfaceExample {
    public static void main(String[] args) {
        if (!PaymentMethod.isValidAmount(500)) {
            throw new IllegalArgumentException("Invalid payment amount");
        }

        PaymentMethod card = new CardPayment();
        PaymentMethod upi = new UpiPayment();

        card.pay(500);
        upi.pay(500);
    }

    private interface PaymentMethod {
        void pay(double amount);

        default void logPayment(double amount) {
            System.out.println("Payment logged: " + amount);
        }

        static boolean isValidAmount(double amount) {
            return amount > 0;
        }
    }

    private static final class CardPayment implements PaymentMethod {
        @Override
        public void pay(double amount) {
            System.out.println("Card payment: " + amount);
            logPayment(amount);
        }
    }

    private static final class UpiPayment implements PaymentMethod {
        @Override
        public void pay(double amount) {
            System.out.println("UPI payment: " + amount);
            logPayment(amount);
        }
    }
}
