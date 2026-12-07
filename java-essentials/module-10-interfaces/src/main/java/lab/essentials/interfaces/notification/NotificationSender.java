package lab.essentials.interfaces.notification;

public interface NotificationSender {
    String send(String recipient, String message);
}
