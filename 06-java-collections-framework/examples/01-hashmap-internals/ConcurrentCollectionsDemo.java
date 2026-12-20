import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentCollectionsDemo
{
    public static void main(String[] args)
    {
        Map<String, Integer> counts = new ConcurrentHashMap<>();
        counts.merge("java", 1, Integer::sum);
        counts.merge("java", 1, Integer::sum);
        counts.putIfAbsent("collections", 1);

        System.out.println(counts);
    }
}
