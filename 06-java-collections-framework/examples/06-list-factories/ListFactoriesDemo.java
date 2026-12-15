import java.util.Arrays;
import java.util.List;

public class ListFactoriesDemo
{
    public static void main(String[] args)
    {
        List<String> fixedSize = Arrays.asList("A", "B", "C");
        fixedSize.set(1, "X");
        System.out.println("Arrays.asList update: " + fixedSize);

        try {
            fixedSize.add("D");
        } catch (UnsupportedOperationException exception) {
            System.out.println("Arrays.asList resize: unsupported");
        }

        List<String> immutable = List.of("A", "B", "C");
        try {
            immutable.set(1, "Y");
        } catch (UnsupportedOperationException exception) {
            System.out.println("List.of update: unsupported");
        }
    }
}
