package cognizant;

import java.util.Map;
import java.util.stream.Collectors;

public class FindDuplicateCharacters
{
    public static void main(String[] args)
    {
        String str = "programming";
        System.out.println("Duplicate characters in the string: " + str);
        findDuplicateCharacters(str);
    }

    private static void findDuplicateCharacters(String str)
    {
        //1st approach
        str.chars().mapToObj(ch -> (char) ch)
                .filter(c -> str.indexOf(c) != str.lastIndexOf(c))
                .distinct()
                .forEach(System.out::println);

        //2nd approach
        Map<Character, Long> map = str.chars().mapToObj(ch -> (char) ch)
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()));

        map.entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .forEach(e -> System.out.println(e.getKey() + " : " + e.getValue()));
    }
}
