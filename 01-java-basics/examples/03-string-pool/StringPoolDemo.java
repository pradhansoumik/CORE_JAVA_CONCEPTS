public class StringPoolDemo {
    public static void main(String[] args) {
        String literal = "java";
        String sameLiteral = "java";
        String compileTimeConcat = "ja" + "va";
        String createdObject = new String("java");

        String prefix = "ja";
        String suffix = "va";
        String runtimeConcat = prefix + suffix;

        System.out.println("literal == sameLiteral: " + (literal == sameLiteral));
        System.out.println("literal == compileTimeConcat: " + (literal == compileTimeConcat));
        System.out.println("literal == createdObject: " + (literal == createdObject));
        System.out.println("literal.equals(createdObject): " + literal.equals(createdObject));
        System.out.println("literal == runtimeConcat: " + (literal == runtimeConcat));
        System.out.println("literal == createdObject.intern(): " + (literal == createdObject.intern()));
    }
}
