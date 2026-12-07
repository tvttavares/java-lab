package lab.essentials.interfaces.notification;

public class EmailSender implements NotificationSender {
    @Override
    public String send(String recipient, String message) {
        return "Email to " + recipient + ": " + message;
    }
}
