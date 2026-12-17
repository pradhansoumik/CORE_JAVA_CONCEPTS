public class RuntimePolymorphism
{
    public static void main(String[] args)
    {
        Notifier emailNotifier = new EmailNotifier();
        Notifier smsNotifier = new SmsNotifier();

        sendNotification(emailNotifier, "Your report is ready");
        sendNotification(smsNotifier, "Your code is 4821");
    }

    private static void sendNotification(Notifier notifier, String message)
    {
        notifier.send(message);
    }

    /**
     * Interface
     */
    private interface Notifier
    {
        void send(String message);
    }

    /**
     * Implementation classes
     */
    private static final class EmailNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("Email: " + message);
        }
    }

    private static final class SmsNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("SMS: " + message);
        }
    }
}

/**
 * Case 1: Instance method → Method Overriding

 * Here:
     - Both methods are instance methods.
     - Child provides its own implementation.
     - Runtime polymorphism takes place.

 * Parent obj = new Child();
   obj.display(); // output - Child

 */
class Parent1
{
    void display()
    {
        System.out.println("Parent");
    }
}

class Child1 extends Parent1
{
    @Override
    void display()
    {
        System.out.println("Child");
    }
}

/**
 * 2. Case 2: Static method → Method Hiding

     Here:
         - Both methods are static.
         - Child declares a method with the same signature.
         - Child's method hides the parent's method.
         - Runtime polymorphism does not take place.

     Parent obj = new Child();
     obj.display(); // Output - Parent

 */
class Parent2 {
    static void display() {
        System.out.println("Parent");
    }
}

class Child2 extends Parent2 {
    static void display() {
        System.out.println("Child");
    }
}
