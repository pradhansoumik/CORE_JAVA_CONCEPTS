public class PolymorphismDemo {
    public static void main(String[] args) {
        Notifier notifier = new EmailNotifier();
        notifier.send("Your report is ready");

        MessageSender sender = new MessageSender();
        sender.send("System alert");
        sender.send("Invoice", "Your invoice is ready");

        Parent parentReference = new Child();
        parentReference.describe();
        Parent.identify();
        Child.identify();
    }

    private interface Notifier {
        void send(String message);
    }

    private static final class EmailNotifier implements Notifier {
        @Override
        public void send(String message) {
            System.out.println("Email: " + message);
        }
    }

    private static final class MessageSender {
        private void send(String message) {
            System.out.println("Default: " + message);
        }

        private void send(String recipient, String message) {
            System.out.println("To " + recipient + ": " + message);
        }
    }

    private static class Parent {
        protected void describe() {
            System.out.println("Parent implementation");
        }

        protected static void identify() {
            System.out.println("Parent static method");
        }
    }

    private static final class Child extends Parent {
        @Override
        public void describe() {
            System.out.println("Child implementation");
        }

        protected static void identify() {
            System.out.println("Child static method hides parent method");
        }
    }
}
