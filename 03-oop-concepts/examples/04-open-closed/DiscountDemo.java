public class DiscountDemo {
    public static void main(String[] args) {
        Checkout checkout = new Checkout();
        DiscountPolicy memberDiscount = amount -> amount * 0.10;
        DiscountPolicy holidayDiscount = amount -> amount * 0.15;

        System.out.printf("Member price: %.2f%n", checkout.finalPrice(100.00, memberDiscount));
        System.out.printf("Holiday price: %.2f%n", checkout.finalPrice(100.00, holidayDiscount));
        System.out.println("Policy: " + memberDiscount.description());
    }

    @FunctionalInterface
    private interface DiscountPolicy {
        double discountFor(double amount);

        default String description() {
            return "discount policy";
        }

        static DiscountPolicy none() {
            return amount -> 0.0;
        }
    }

    private static final class Checkout {
        private double finalPrice(double amount, DiscountPolicy policy) {
            return amount - policy.discountFor(amount);
        }
    }
}
