import java.util.HashSet;
import java.util.Set;

public class HashSetEqualityDemo
{
    public static void main(String[] args)
    {
        Set<Employee> employees = new HashSet<>();
        employees.add(new Employee(7, "Mina"));
        employees.add(new Employee(7, "Mina"));

        System.out.println("Unique employees: " + employees.size());
    }

    private record Employee(int id, String name) {
    }
}
