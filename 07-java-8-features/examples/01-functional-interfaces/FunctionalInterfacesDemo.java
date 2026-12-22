import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class FunctionalInterfacesDemo
{
    public static void main(String[] args)
    {
        Predicate<String> isJava = text -> "Java".equals(text);
        Predicate<String> startsWithJ = text -> text.startsWith("J");
        Function<String, String> normalize = String::trim;
        normalize = normalize.andThen(text -> text.toUpperCase(Locale.ROOT));
        Consumer<String> print = System.out::println;
        Supplier<String> defaultLanguage = () -> "Java";

        System.out.println("matches both = " + isJava.and(startsWithJ).test("Java"));
        System.out.println("normalized = " + normalize.apply("  streams  "));
        print.accept("consumer receives a value");
        System.out.println("supplied = " + defaultLanguage.get());
    }
}