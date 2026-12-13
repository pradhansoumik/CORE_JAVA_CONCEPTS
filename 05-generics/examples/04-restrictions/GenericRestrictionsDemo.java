import java.util.ArrayList;
import java.util.List;

public class GenericRestrictionsDemo {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>();
        names.add("Mina");
        System.out.println(names);
        System.out.println("Use List<T> instead of creating a generic array directly.");
    }

    private static <T> List<T> createValues() {
        return new ArrayList<>();
    }
}
