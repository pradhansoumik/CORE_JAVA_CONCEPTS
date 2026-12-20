import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CollectionChoiceDemo
{
    public static void main(String[] args)
    {
        List<Employee> employees = new ArrayList<>(List.of(
                new Employee("Mina", 90000),
                new Employee("Asha", 110000)));

        employees.sort(Comparator.comparingInt(Employee::salary).reversed());
        System.out.println(employees);

        Map<Integer, Employee> byId = new HashMap<>();
        byId.put(1, employees.get(0));
        System.out.println(byId.get(1));
    }

    private record Employee(String name, int salary) {
    }
}
