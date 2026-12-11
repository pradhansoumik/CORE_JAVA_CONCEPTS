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
