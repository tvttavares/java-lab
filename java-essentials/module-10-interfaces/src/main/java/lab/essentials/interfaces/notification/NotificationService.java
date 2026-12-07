package lab.essentials.interfaces.notification;

import java.util.Objects;

public class NotificationService {
    private final NotificationSender sender;

    public NotificationService(NotificationSender sender) {
        this.sender = Objects.requireNonNull(sender, "sender");
    }

    public String notifyCustomer(String recipient, String message) {
        return sender.send(recipient, message);
    }
}
