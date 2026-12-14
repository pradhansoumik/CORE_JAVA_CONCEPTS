import java.util.ArrayList;
import java.util.List;

public class WildcardsPecsDemo
{
    public static void main(String[] args)
    {
        List<Integer> scores = new ArrayList<>(List.of(80, 90));
        addDefaultScore(scores);
        System.out.println(sum(scores));

        List<Number> numbers = new ArrayList<>();
        addDefaultScore(numbers);
        System.out.println(numbers);
    }

    private static double sum(List<? extends Number> values)
    {
        double total = 0;
        for (Number value : values) {
            total += value.doubleValue();
        }
        return total;
    }

    private static void addDefaultScore(List<? super Integer> values)
    {
        values.add(0);
    }
}
