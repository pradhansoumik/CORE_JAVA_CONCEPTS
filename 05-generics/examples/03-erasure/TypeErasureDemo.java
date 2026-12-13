import java.util.ArrayList;
import java.util.List;

public class TypeErasureDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>();
        names.add("Asha");
        printRuntimeType(names);
        addLegacyValue(names);

        try {
            String name = names.get(1);
            System.out.println(name);
        } catch (ClassCastException exception) {
            System.out.println("Compiler-inserted cast failed: " + exception.getMessage());
        }
    }

    private static void printRuntimeType(List<String> values) {
        System.out.println("Runtime type: " + values.getClass().getSimpleName());
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addLegacyValue(List values) {
        values.add(42);
    }
}
