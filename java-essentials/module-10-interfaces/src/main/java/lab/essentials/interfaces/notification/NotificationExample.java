package lab.essentials.interfaces.notification;

public class NotificationExample {
    public static void main(String[] args) {
        NotificationService email = new NotificationService(new EmailSender());
        NotificationService sms = new NotificationService(new SmsSender());
        System.out.println(email.notifyCustomer("Alex", "Order ready"));
        System.out.println(sms.notifyCustomer("Alex", "Order ready"));
        System.out.println(new TightlyCoupledService().notifyCustomer("Alex", "Order ready"));
    }
}
