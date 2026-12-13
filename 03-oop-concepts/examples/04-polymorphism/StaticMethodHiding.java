/**
 * static method → declared type; overridden instance method → actual object type.

 * Think of it this way:
    - Same instance method in parent and child = Overriding.
    - Same static method in parent and child = Hiding.

 * Static methods are hidden, not dynamically dispatched/overridden.
    - The `main()` method is static, so it is also hidden, not overridden.

 *   For an overridden instance method, Java uses dynamic method dispatch: at runtime, it calls the implementation belonging to the actual object’s class.
 */
public class StaticMethodHiding
{
    public static void main(String[] args)
    {
        Parent parentReference = new Child();

        //static methods are resolved based on the reference type at compile time, not the actual object type.
        parentReference.identify(); // Selected from the declared reference type: Parent

        // Not static
        parentReference.describe(); // Selected from the runtime object: Child

        Child.identify();
        parentReference.main(args);

        Parent.main(args);
        Child.main(args);
    }

    private static class Parent
    {
        protected static void identify()
        {
            System.out.println("Parent static method");
        }

        protected void describe()
        {
            System.out.println("Parent instance method");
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

        @Override
        protected void describe()
        {
            System.out.println("Child instance method overrides parent method");
        }

        public static void main(String[] args)
        {
            System.out.println("Child main method hides parent main");
        }
    }
}
