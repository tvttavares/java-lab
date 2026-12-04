package lab.essentials.exceptions.resources;

public class ResourceExample {
    public static final class DemoResource implements AutoCloseable {
        private boolean closed;
        private final boolean failOnClose;

        public DemoResource(boolean failOnClose) {
            this.failOnClose = failOnClose;
        }

        public boolean isClosed() {
            return closed;
        }

        public void use(boolean fail) {
            if (closed) {
                throw new IllegalStateException("Resource is closed");
            }
            if (fail) {
                throw new IllegalStateException("Use failed");
            }
        }

        @Override
        public void close() {
            closed = true;
            if (failOnClose) {
                throw new IllegalStateException("Close failed");
            }
        }
    }

    public static void useAndClose(DemoResource resource, boolean failOnUse) {
        // The resource implements AutoCloseable, so Java calls close() when this block exits,
        // whether use() succeeds or throws. No explicit close() call is needed here.
        try (resource) {
            resource.use(failOnUse);
        }
        // If both use() and close() throw, the use() exception propagates and the close()
        // exception is attached to it as suppressed. If only close() throws, it propagates.
    }

    public static void main(String[] args) {
        DemoResource resource = new DemoResource(true);
        try {
            useAndClose(resource, true);
        } catch (IllegalStateException exception) {
            System.err.println("Primary exception: " + exception.getMessage());
            for (Throwable suppressed : exception.getSuppressed()) {
                System.err.println("Suppressed exception: " + suppressed.getMessage());
            }
        }
        System.out.println("Resource closed: " + resource.isClosed());
    }
}
