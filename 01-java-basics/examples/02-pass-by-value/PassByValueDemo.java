public class PassByValueDemo {
    public static void main(String[] args) {
        int count = 10;
        increment(count);
        System.out.println("count after increment = " + count);

        Box box = new Box(10);
        changeValue(box);
        System.out.println("box.value after changeValue = " + box.value);

        reassign(box);
        System.out.println("box.value after reassign = " + box.value);
    }

    private static void increment(int value) {
        value++;
    }

    private static void changeValue(Box value) {
        value.value = 20;
    }

    private static void reassign(Box value) {
        value = new Box(99);
    }

    private static final class Box {
        private int value;

        private Box(int value) {
            this.value = value;
        }
    }
}
