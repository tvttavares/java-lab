package lab.essentials.interfaces.notification;

public class TightlyCoupledService {
    private final EmailSender sender = new EmailSender();

    public String notifyCustomer(String recipient, String message) {
        return sender.send(recipient, message);
    }
}
