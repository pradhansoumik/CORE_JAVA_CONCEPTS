import java.util.Arrays;

public class ArrayCopyAliasDemo {
    public static void main(String[] args) {
        int[] original = {10, 20, 30};
        int[] alias = original;
        int[] copy = Arrays.copyOf(original, original.length);

        alias[0] = 99;
        System.out.println("original after alias mutation = " + Arrays.toString(original));

        copy[1] = 77;
        System.out.println("original after copy mutation = " + Arrays.toString(original));
        System.out.println("copy = " + Arrays.toString(copy));
    }
}
