import java.util.Arrays;

public class ArrayBasicsDemo {
    public static void main(String[] args) {
        int[] primitiveArray = new int[3];
        String[] objectArray = new String[3];

        primitiveArray[0] = 10;
        objectArray[0] = "Java";

        System.out.println("primitive array = " + Arrays.toString(primitiveArray));
        System.out.println("object array = " + Arrays.toString(objectArray));
        System.out.println("length = " + primitiveArray.length);

        try {
            System.out.println(primitiveArray[3]);
        } catch (ArrayIndexOutOfBoundsException exception) {
            System.out.println("invalid index -> ArrayIndexOutOfBoundsException");
        }
    }
}
