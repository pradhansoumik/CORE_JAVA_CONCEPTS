public class TryWithResourcesDemo {
    public static void main(String[] args) {
        try (DemoResource first = new DemoResource("first");
             DemoResource second = new DemoResource("second")) {
            System.out.println("Processing resources");
            throw new IllegalStateException("body failed");
        } catch (IllegalStateException exception) {
            System.out.println("Primary exception: " + exception.getMessage());
            for (Throwable suppressed : exception.getSuppressed()) {
                System.out.println("Suppressed exception: " + suppressed.getMessage());
            }
        }
    }

    private static class DemoResource implements AutoCloseable {
        private final String name;

        DemoResource(String name) {
            this.name = name;
        }

        @Override
        public void close() {
            System.out.println("Closing " + name);
            throw new IllegalStateException(name + " close failed");
        }
    }
}
