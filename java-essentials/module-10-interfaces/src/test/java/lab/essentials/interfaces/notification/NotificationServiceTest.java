package lab.essentials.interfaces.notification;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationServiceTest {
    @Test
    void implementationsAreInterchangeableWithoutChangingTheService() {
        assertEquals("Email to Alex: Ready", new NotificationService(new EmailSender()).notifyCustomer("Alex", "Ready"));
        assertEquals("SMS to Alex: Ready", new NotificationService(new SmsSender()).notifyCustomer("Alex", "Ready"));
    }

    @Test
    void serviceDelegatesArgumentsToInjectedCollaborator() {
        List<String> calls = new ArrayList<>();
        NotificationSender fake = (recipient, message) -> {
            calls.add(recipient + ":" + message);
            return "sent";
        };
        assertEquals("sent", new NotificationService(fake).notifyCustomer("Alex", "Ready"));
        assertEquals(List.of("Alex:Ready"), calls);
    }

    @Test
    void constructorRejectsMissingDependency() {
        assertThrows(NullPointerException.class, () -> new NotificationService(null));
    }
}
