public class StaticMethodHiding
{
    public static void main(String[] args)
    {
        Parent.identify();
        Child.identify();

        Parent.main(args);
        Child.main(args);
    }

    private static class Parent
    {
        protected static void identify()
        {
            System.out.println("Parent static method");
        }

        public static void main(String[] args)
        {
            System.out.println("Parent main method");
        }
    }

    private static final class Child extends Parent
    {
        protected static void identify()
        {
            System.out.println("Child static method hides parent method");
        }

        public static void main(String[] args)
        {
            System.out.println("Child main method hides parent main");
        }
    }
}
