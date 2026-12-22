import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamPipelineDemo
{
    public static void main(String[] args)
    {
        AtomicInteger visited = new AtomicInteger();
        Stream.of(1, 2, 3).filter(value -> {
            visited.incrementAndGet();
            return value > 0;
        });
        System.out.println("visited without terminal operation = " + visited.get());

        List<Integer> result = Arrays.asList(1, 2, 3, 4, 5, 6).stream()
                .filter(value -> value % 2 == 0)
                .map(value -> value * 10)
                .skip(1)
                .limit(2)
                .collect(Collectors.toList());
        System.out.println("filtered, mapped, skipped, limited = " + result);

        List<String> words = Arrays.asList("core java", "stream api");
        List<String> tokens = words.stream()
                .flatMap(line -> Arrays.stream(line.split(" ")))
                .collect(Collectors.toList());
        System.out.println("flattened tokens = " + tokens);
    }
}