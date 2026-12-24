package ZeMoSoLabs;

import java.util.*;
import java.util.stream.Collectors;

public class ZemosoLab2ndMain {
    public static void main(String[] args) {
        System.out.println("ZeMoSo Lab 2nd Technical Round Questions");

        //find the longest word.
        List<String> words = Arrays.asList("Java", "Stream", "API", "Development");
        words.stream().max(Comparator.comparingLong(String::length))
                .ifPresent(longestWord -> System.out.println("The longest word is: " + longestWord));


        //find the maximum word count.
        List<String> words1 = Arrays.asList("Java", "Python", "C", "Java", "C++", "Python", "Go", "Rust", "C");
        Map<String, Long> map = words1.stream().collect(Collectors.groupingBy(word -> word, Collectors.counting()));
        map.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresent(maxEntry -> System.out.println("The word with maximum count is: " + maxEntry.getKey() + " with count: " + maxEntry.getValue()));

        //handle edge cases like multiple words with same maximum count.
        long maxCount = Collections.max(map.values());
        List<String> maxCountWords = map.entrySet().stream()
                .filter(entry -> entry.getValue() == maxCount)
                .map(Map.Entry::getKey)
                .toList();
        System.out.println("Words with maximum count (" + maxCount + "): " + maxCountWords);

    }
}
