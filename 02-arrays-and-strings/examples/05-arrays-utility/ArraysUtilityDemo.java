import java.util.Arrays;

public class ArraysUtilityDemo {
    public static void main(String[] args) {
        int[] numbers = {40, 10, 30, 20};

        Arrays.sort(numbers);
        System.out.println("sorted = " + Arrays.toString(numbers));

        int index = Arrays.binarySearch(numbers, 30);
        System.out.println("index of 30 = " + index);

        int[] copy = Arrays.copyOf(numbers, numbers.length);
        Arrays.fill(copy, -1);

        System.out.println("copy = " + Arrays.toString(copy));
        System.out.println("arrays equal = " + Arrays.equals(numbers, copy));
    }
}
