import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class EqualityAndHashCodeDemo {
    public static void main(String[] args) {
        EmployeeKey first = new EmployeeKey("E-104");
        EmployeeKey second = new EmployeeKey("E-104");

        System.out.println("same reference: " + (first == second));
        System.out.println("logically equal: " + first.equals(second));
        System.out.println("same hash code: " + (first.hashCode() == second.hashCode()));

        Set<EmployeeKey> employees = new HashSet<>();
        employees.add(first);
        employees.add(second);
        System.out.println("unique keys in set: " + employees.size());
    }

    private static final class EmployeeKey {
        private final String id;

        private EmployeeKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof EmployeeKey)) {
                return false;
            }
            EmployeeKey that = (EmployeeKey) other;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }
}
