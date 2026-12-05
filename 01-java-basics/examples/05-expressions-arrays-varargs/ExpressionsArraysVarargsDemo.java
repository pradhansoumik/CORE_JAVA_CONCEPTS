public class ExpressionsArraysVarargsDemo {
    public static void main(String[] args) {
        System.out.println("5 / 2 = " + (5 / 2));
        System.out.println("5 / 2.0 = " + (5 / 2.0));

        int[] values = {2, 4, 6};
        System.out.println("array length = " + values.length);
        System.out.println("values[1] = " + values[1]);

        System.out.println("sum = " + sum(1, 2, 3));

        boolean result = false && checkRightSide();
        System.out.println("false && checkRightSide() = " + result);
    }

    private static int sum(int... values) {
        int total = 0;
        for (int value : values) {
            total += value;
        }
        return total;
    }

    private static boolean checkRightSide() {
        System.out.println("right side evaluated");
        return true;
    }
}
