import java.io.IOException;

public class PropagationDemo {
    public static void main(String[] args) {
        try {
            loadConfiguration();
        } catch (ConfigurationException exception) {
            System.out.println("Handled at application boundary: " + exception.getMessage());
            System.out.println("Original cause: " + exception.getCause().getMessage());
        }
    }

    private static void loadConfiguration() throws ConfigurationException {
        try {
            readConfigurationFile();
        } catch (IOException exception) {
            throw new ConfigurationException("Configuration could not be loaded", exception);
        }
    }

    private static void readConfigurationFile() throws IOException {
        throw new IOException("configuration file is unavailable");
    }

    private static class ConfigurationException extends Exception {
        ConfigurationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
