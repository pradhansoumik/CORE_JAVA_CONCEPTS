import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class StreamCodingExercises
{
    public static void main(String[] args)
    {
        List<String> words = Arrays.asList(
                "Java", "Python", "C", "Java", "C++", "Python", "Go", "Rust", "C");
        List<Employee> employees = Arrays.asList(
                new Employee("Mina", "IT", 110_000),
                new Employee("Asha", "IT", 125_000),
                new Employee("Ravi", "Sales", 100_000));

        System.out.println("longest = " + longestWord(Arrays.asList("Java", "Stream", "API", "Development")));
        System.out.println("frequencies = " + wordFrequencies(words));
        System.out.println("most frequent = " + mostFrequentWord(words).orElse("<empty>"));
        System.out.println("duplicate characters = " + duplicateCharacters("Streams are useful"));
        System.out.println("employees by salary = " + sortBySalary(employees));
        System.out.println("IT salaries = " + salariesForDepartment(employees, "IT"));
    }

    static Optional<String> longestWord(List<String> words) {
        return words.stream()
                .sorted(Comparator.comparingInt(String::length).reversed()
                        .thenComparing(Comparator.naturalOrder()))
                .findFirst();
    }

    static Map<String, Long> wordFrequencies(List<String> words) {
        return words.stream().collect(Collectors.groupingBy(
                Function.identity(), LinkedHashMap::new, Collectors.counting()));
    }

    static Optional<String> mostFrequentWord(List<String> words) {
        Map<String, Long> frequencies = wordFrequencies(words);
        long highestCount = frequencies.values().stream()
                .mapToLong(Long::longValue)
                .max()
                .orElse(0);

        return frequencies.entrySet().stream()
                .filter(entry -> entry.getValue() == highestCount)
                .map(Map.Entry::getKey)
                .sorted()
                .findFirst();
    }

    static List<Character> duplicateCharacters(String input) {
        Map<Character, Long> frequencies = input.chars()
                .mapToObj(value -> (char) value)
                .filter(character -> !Character.isWhitespace(character))
                .collect(Collectors.groupingBy(
                        Function.identity(), LinkedHashMap::new, Collectors.counting()));

        return frequencies.entrySet().stream()
                .filter(entry -> entry.getValue() > 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    static List<Employee> sortBySalary(List<Employee> employees) {
        return employees.stream()
                .sorted(Comparator.comparingInt(Employee::getSalary)
                        .thenComparing(Employee::getName))
                .collect(Collectors.toList());
    }

    static List<Integer> salariesForDepartment(List<Employee> employees, String department) {
        Predicate<Employee> belongsToDepartment = employee ->
                department.equals(employee.getDepartment());

        return employees.stream()
                .filter(belongsToDepartment)
                .map(Employee::getSalary)
                .collect(Collectors.toList());
    }

    private static final class Employee {
        private final String name;
        private final String department;
        private final int salary;

        private Employee(String name, String department, int salary) {
            this.name = name;
            this.department = department;
            this.salary = salary;
        }

        private String getName() {
            return name;
        }

        private String getDepartment() {
            return department;
        }

        private int getSalary() {
            return salary;
        }

        @Override
        public String toString() {
            return name + "($" + salary + ")";
        }
    }
}