import java.util.Optional;

public class OptionalDemo
{
    public static void main(String[] args)
    {
        Optional<Person> person = findPerson(7);

        String street = person
                .flatMap(Person::getAddress)
                .map(Address::getStreet)
                .filter(value -> !value.isEmpty())
                .orElse("Unknown street");
        System.out.println("street = " + street);

        Optional<String> present = Optional.of("Java");
        String eager = present.orElse(createFallback());
        String lazy = present.orElseGet(OptionalDemo::createFallback);
        System.out.println("orElse result = " + eager);
        System.out.println("orElseGet result = " + lazy);
    }

    private static Optional<Person> findPerson(int id) {
        if (id == 7) {
            return Optional.of(new Person(new Address("Main Street")));
        }
        return Optional.empty();
    }

    private static String createFallback() {
        System.out.println("fallback evaluated");
        return "No value";
    }

    private static final class Person {
        private final Address address;

        private Person(Address address) {
            this.address = address;
        }

        private Optional<Address> getAddress() {
            return Optional.ofNullable(address);
        }
    }

    private static final class Address {
        private final String street;

        private Address(String street) {
            this.street = street;
        }

        private String getStreet() {
            return street;
        }
    }
}