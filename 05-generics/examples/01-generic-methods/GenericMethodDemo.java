import java.util.List;

public class GenericMethodDemo {
    public static void main(String[] args) {
        Box<String> message = new Box<>("generic value");
        System.out.println(message.get());
        System.out.println(first(List.of("first", "second")));
        System.out.println(twice(21));
    }

    private static <T> T first(List<T> values) {
        return values.get(0);
    }

    private static <T extends Number> double twice(T value) {
        return value.doubleValue() * 2;
    }

    private static class Box<T> {
        private final T value;

        Box(T value) {
            this.value = value;
        }

        T get() {
            return value;
        }
    }
}
