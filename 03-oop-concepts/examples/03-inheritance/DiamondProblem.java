public class DiamondProblem
{
    public static void main(String[] args)
    {
        MultiFunctionDevice device = new MultiFunctionDevice();
        System.out.println(device.start());
    }

    private interface Printer {
        default String start() {
            return "Printer ready";
        }
    }

    private interface Scanner {
        default String start() {
            return "Scanner ready";
        }
    }

    private static final class MultiFunctionDevice implements Printer, Scanner
    {
        @Override
        public String start() {
            return Printer.super.start() + "; " + Scanner.super.start();
        }
    }
}
