public class InheritanceDiamondDemo {
    public static void main(String[] args) {
        Employee employee = new Employee("Asha", 104);
        System.out.println(employee.description());

        MultiFunctionDevice device = new MultiFunctionDevice();
        System.out.println(device.start());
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

    private interface Printer {
        default String start() {
            return "Printer ready";
        }
    }

    private interface Scanner {
        default String start() {
            return "Scanner ready";
        }
    }

    private static final class MultiFunctionDevice implements Printer, Scanner {
        @Override
        public String start() {
            return Printer.super.start() + "; " + Scanner.super.start();
        }
    }
}
