public class StringPoolDemoApp {
    public static void main(String[] args) {
        String first = "java";
        String second = "java";
        String compileTime = "ja" + "va";
        String explicitlyCreated = new String("java");

        String prefix = "ja";
        String runtime = prefix + "va";

        System.out.println("literal identity: " + (first == second));
        System.out.println("compile-time identity: " + (first == compileTime));
        System.out.println("explicit identity: " + (first == explicitlyCreated));
        System.out.println("explicit content equality: " + first.equals(explicitlyCreated));
        System.out.println("runtime identity: " + (first == runtime));
        System.out.println("interned identity: " + (first == explicitlyCreated.intern()));
    }
}
