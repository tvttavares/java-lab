package lab.essentials.exceptions.resources;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceExampleTest {
    @Test
    void closesOnSuccessAndOnFailure() {
        ResourceExample.DemoResource success = new ResourceExample.DemoResource(false);
        ResourceExample.useAndClose(success, false);
        assertTrue(success.isClosed());

        ResourceExample.DemoResource failure = new ResourceExample.DemoResource(false);
        assertThrows(IllegalStateException.class, () -> ResourceExample.useAndClose(failure, true));
        assertTrue(failure.isClosed());
    }

    @Test
    void preservesThePrimaryFailureAndSuppressesTheCloseFailure() {
        ResourceExample.DemoResource resource = new ResourceExample.DemoResource(true);
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> ResourceExample.useAndClose(resource, true));

        assertEquals("Use failed", exception.getMessage());
        assertEquals(1, exception.getSuppressed().length);
        assertEquals("Close failed", exception.getSuppressed()[0].getMessage());
        assertTrue(resource.isClosed());
    }

    @Test
    void propagatesCloseFailureWhenUseSucceeds() {
        ResourceExample.DemoResource resource = new ResourceExample.DemoResource(true);
        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> ResourceExample.useAndClose(resource, false));
        assertEquals("Close failed", exception.getMessage());
        assertEquals(0, exception.getSuppressed().length);
        assertTrue(resource.isClosed());
    }
}
