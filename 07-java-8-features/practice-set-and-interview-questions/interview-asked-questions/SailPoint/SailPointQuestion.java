package SailPoint;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SailPointQuestion {
    public static void main(String[] args) {
        String sentence = "I am successful in Java coding";
        //output will be :- successful s 3.
        //word with most repeating characters

        //get each word count
        String[] word = sentence.split(" ");
        Map<String, Long> wordCount = Arrays.stream(word).collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        System.out.println(wordCount);

        // Step 1: Build character frequency map per word
        Map<String, Map<Character, Long>> charCountPerWord = wordCount.keySet().stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        words -> words.chars()
                                .mapToObj(ch -> (char) ch)
                                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                ));
        System.out.println(charCountPerWord);

        // Step 2: Find the word with the most repeating character
        Optional<Map.Entry<String, Map.Entry<Character, Long>>> result = charCountPerWord.entrySet().stream()
                .flatMap(entry -> entry.getValue().entrySet().stream()
                        .map(charEntry -> Map.entry(entry.getKey(), charEntry)))
                .max(Comparator.comparingLong(e -> e.getValue().getValue()));

        System.out.println(result);

    }
}
