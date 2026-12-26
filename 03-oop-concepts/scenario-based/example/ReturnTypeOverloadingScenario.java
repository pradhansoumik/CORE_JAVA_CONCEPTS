public class ReturnTypeOverloadingScenario
{
    public static void main(String[] args)
    {
        System.out.println("integer result: " + getValue());
        System.out.println("text result: " + getValue(true));
    }

    private static int getValue() {
        return 1;
    }

    private static String getValue(boolean asText) {
        return asText ? "one" : "zero";
    }

    /**
     * Invalid overload: same method name and parameters; only the return type differs.
     * CTE - 'getValue()' is already defined in 'ReturnTypeOverloadingScenario'
     */
    // private static String getValue()
    // {
    //     return "one";
    // }
}
