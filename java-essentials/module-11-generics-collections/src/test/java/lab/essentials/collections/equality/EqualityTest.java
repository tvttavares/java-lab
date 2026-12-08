package lab.essentials.collections.equality;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EqualityTest {
    @Test
    void manuallyImplementedEqualityAndHashCodeFollowTheContract() {
        ProductCode first = new ProductCode("P1");
        ProductCode second = new ProductCode("P1");
        ProductCode third = new ProductCode("P1");
        assertTrue(first.equals(first));
        assertTrue(first.equals(second) && second.equals(first));
        assertTrue(first.equals(second) && second.equals(third) && first.equals(third));
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(null));
        assertFalse(first.equals("P1"));
        assertNotEquals(first, new ProductCode("P2"));
        assertTrue(new HashSet<>(Set.of(first)).contains(second));
    }

    @Test
    void objectIdentityAndRecordValueEqualityLeadToDifferentSetSizes() {
        assertEquals(2, new HashSet<>(Set.of(new IdentityCustomer("C1"), new IdentityCustomer("C1"))).size());
        CustomerKey first = new CustomerKey("C1");
        CustomerKey second = new CustomerKey("C1");
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        Set<CustomerKey> keys = new HashSet<>();
        assertTrue(keys.add(first));
        assertFalse(keys.add(second));
        assertTrue(keys.contains(new CustomerKey("C1")));
        assertEquals("Ada", Map.of(first, "Ada").get(second));
    }

    @Test
    void equalHashCodesDoNotMakeUnequalObjectsEqual() {
        CollisionKey first = new CollisionKey("C1");
        CollisionKey second = new CollisionKey("C2");
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, second);
        Map<CollisionKey, String> map = new HashMap<>();
        map.put(first, "Ada");
        map.put(second, "Grace");
        assertEquals(2, map.size());
        assertEquals("Grace", map.get(new CollisionKey("C2")));
    }

    @Test
    void mutatingAKeyAfterInsertionCanBreakLookup() {
        MutableKey key = new MutableKey(1);
        Set<MutableKey> keys = new HashSet<>();
        keys.add(key);
        key.id = 2;
        assertFalse(keys.contains(key));
    }

    private static final class MutableKey {
        private int id;

        private MutableKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof MutableKey key && id == key.id;
        }

        @Override
        public int hashCode() {
            return id;
        }
    }
}
