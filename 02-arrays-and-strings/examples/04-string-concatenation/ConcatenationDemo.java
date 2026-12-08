public class ConcatenationDemo {
    public static void main(String[] args) {
        int count = 1000;

        String stringResult = "";
        for (int i = 0; i < count; i++) {
            stringResult = stringResult + i;
        }

        StringBuilder builderResult = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builderResult.append(i);
        }

        System.out.println("String result starts with: " + stringResult.substring(0, 2));
        System.out.println("StringBuilder result starts with: " + builderResult.substring(0, 2));
        System.out.println("String result length: " + stringResult.length());
        System.out.println("StringBuilder result length: " + builderResult.length());
    }
}
