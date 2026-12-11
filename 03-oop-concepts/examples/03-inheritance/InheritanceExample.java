public class InheritanceExample {
    public static void main(String[] args) {
        Employee employee = new Employee("Asha", 104);
        System.out.println(employee.description());
    }

    private static class Person {
        private final String name;

        private Person(String name) {
            this.name = name;
            System.out.println("Person constructor: " + name);
        }

        protected String name() {
            return name;
        }
    }

    private static final class Employee extends Person {
        private final int employeeId;

        private Employee(String name, int employeeId) {
            super(name);
            this.employeeId = employeeId;
            System.out.println("Employee constructor: " + employeeId);
        }

        private String description() {
            return name() + " (" + employeeId + ")";
        }
    }
}
