package lab.essentials.collections.equality;

import java.util.HashSet;
import java.util.Set;

public class EqualityExample {
    public static void main(String[] args) {
        Set<IdentityCustomer> identities = new HashSet<>();
        identities.add(new IdentityCustomer("C1"));
        identities.add(new IdentityCustomer("C1"));
        Set<CustomerKey> values = new HashSet<>();
        values.add(new CustomerKey("C1"));
        values.add(new CustomerKey("C1"));
        Set<CollisionKey> collisions = new HashSet<>();
        collisions.add(new CollisionKey("C1"));
        collisions.add(new CollisionKey("C2"));
        System.out.println("Identity-based size: " + identities.size());
        System.out.println("Value-based size: " + values.size());
        System.out.println("Distinct keys with the same hash: " + collisions.size());
        System.out.println("Manual value equality: " + new ProductCode("P1").equals(new ProductCode("P1")));
    }
}
