public class AbstractionExample {
    public static void main(String[] args) {
        Employee permanent = new PermanentEmployee("Asha", 80000);
        Employee contract = new ContractEmployee("Dev", 60000);

        System.out.println(permanent.identity() + " salary: " + permanent.calculateSalary());
        System.out.println(contract.identity() + " salary: " + contract.calculateSalary());
    }

    private abstract static class Employee {
        private final String name;

        private Employee(String name) {
            this.name = name;
        }

        protected final String identity() {
            return name;
        }

        protected abstract double calculateSalary();
    }

    private static final class PermanentEmployee extends Employee {
        private final double salary;

        private PermanentEmployee(String name, double salary) {
            super(name);
            this.salary = salary;
        }

        @Override
        protected double calculateSalary() {
            return salary;
        }
    }

    private static final class ContractEmployee extends Employee {
        private final double monthlyAmount;

        private ContractEmployee(String name, double monthlyAmount) {
            super(name);
            this.monthlyAmount = monthlyAmount;
        }

        @Override
        protected double calculateSalary() {
            return monthlyAmount;
        }
    }
}
