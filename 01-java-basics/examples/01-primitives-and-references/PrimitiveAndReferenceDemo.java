public class PrimitiveAndReferenceDemo {
    public static void main(String[] args) {
        int originalCount = 7;
        int copiedCount = originalCount;
        copiedCount = 9;

        System.out.println("originalCount = " + originalCount);
        System.out.println("copiedCount = " + copiedCount);

        Box first = new Box(10);
        Box alias = first;
        alias.value = 20;

        System.out.println("first.value = " + first.value);
        System.out.println("alias.value = " + alias.value);
    }

    private static final class Box {
        private int value;

        private Box(int value) {
            this.value = value;
        }
    }
}
