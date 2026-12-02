package lab.essentials.composition.order;

import java.math.BigDecimal;

public class OrderExample {
    public static void main(String[] args) {
        Client client = new Client("Taylor");
        Order order = new Order(client);
        order.addItem(new Product("Notebook", new BigDecimal("12.50")), 2);
        order.addItem(new Product("Pen", new BigDecimal("1.25")), 4);

        System.out.println("Client: " + order.client().name());
        System.out.println("Items: " + order.items().size());
        System.out.println("Total: " + order.total());
        System.out.println("Status: " + order.status().label());
        order.submit();
        order.ship();
        System.out.println("Final status: " + order.status().label());
    }
}
