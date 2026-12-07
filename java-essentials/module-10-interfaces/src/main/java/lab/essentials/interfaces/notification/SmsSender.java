package lab.essentials.interfaces.notification;

public class SmsSender implements NotificationSender {
    @Override
    public String send(String recipient, String message) {
        return "SMS to " + recipient + ": " + message;
    }
}
