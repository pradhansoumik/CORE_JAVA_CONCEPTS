public class ExceptionHierarchyDemo {
    public static void main(String[] args) {
        try {
            validateAge(-1);
        } catch (IllegalArgumentException exception) {
            System.out.println("Handled unchecked exception: " + exception.getMessage());
        }

        try {
            requirePositive(0);
        } catch (IllegalArgumentException exception) {
            System.out.println("Specific catch selected: " + exception.getMessage());
        }
    }

    private static void validateAge(int age) {
        if (age < 0) {
            throw new IllegalArgumentException("age cannot be negative");
        }
    }

    private static void requirePositive(int value) {
        if (value <= 0) {
            throw new IllegalArgumentException("value must be positive");
        }
    }
}
