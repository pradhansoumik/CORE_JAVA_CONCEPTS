package conceptAndCoding;

import java.util.Objects;
import java.util.Optional;

/**
 * to avoid unpredictable null pointer exception using Optional class
 */
public class OptionalDemo
{
    public static void main(String[] args)
    {
        System.out.println("++++++ Optional Demo ++++++");

        Customers customers = new Customers(1, null, "abc@gmail.com");

        /**
         * Using Optional to handle potential null values
         * create an Optional object with empty, of, ofNullable methods
         */

        Optional<Objects> emptyOptional = Optional.empty();
        System.out.println("Empty Optional: " + emptyOptional);

        //Optional<String> name = Optional.of(customers.getName());// This will throw NullPointerException if name is null
        //System.out.println("Name: " + name);

        Optional<String> customersName = Optional.ofNullable(customers.getName());// This will create an Optional that can be empty if name is null
        System.out.println("Customer Name: " + customersName);

        if (customersName.isPresent()) {
            System.out.println("Customer Name is present: " + customersName.get());
        } else {
            System.out.println("Customer Name is not present");
        }

        //default value using orElse
        String nameOrDefault = customersName.orElse("Default Name");
        System.out.println("Customer Name or Default: " + nameOrDefault);


        //using lambda expression with orElseGet
        String nameOrGenerated = customersName.orElseGet(() -> "Generated Name");
        System.out.println("Customer Name or Generated: " + nameOrGenerated);

        //throwing exception if value is not present
        //String s = customersName.orElseThrow(() -> new IllegalArgumentException("Name not found for customer"));

        String s1 = customersName.map(String::toUpperCase).orElseGet(() -> "Default Name in Uppercase");
        System.out.println("Mapped Customer Name or Default: " + s1);

    }

}
