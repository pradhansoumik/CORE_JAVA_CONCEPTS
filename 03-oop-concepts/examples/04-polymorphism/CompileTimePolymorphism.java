public class CompileTimePolymorphism
{
    public static void main(String[] args)
    {
        MessageSender sender = new MessageSender();
        sender.send("System alert");
        sender.send("Invoice", "Your invoice is ready");
    }

    private static final class MessageSender
    {
        private void send(String message) {
            System.out.println("Default: " + message);
        }

        private void send(String recipient, String message) {
            System.out.println("To " + recipient + ": " + message);
        }
    }
}
