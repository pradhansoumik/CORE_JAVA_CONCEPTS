import java.io.IOException;

public class MultiCatchDemo {
    public static void main(String[] args) {
        handleInput("missing-file");
        handleInput("bad-number");
    }

    private static void handleInput(String input) {
        try {
            processInput(input);
        } catch (IOException | IllegalArgumentException exception) {
            System.out.println("Could not process " + input + ": " + exception.getMessage());
        }
    }

    private static void processInput(String input) throws IOException {
        if ("missing-file".equals(input)) {
            throw new IOException("file was not found");
        }
        if ("bad-number".equals(input)) {
            throw new IllegalArgumentException("number format is invalid");
        }
    }
}