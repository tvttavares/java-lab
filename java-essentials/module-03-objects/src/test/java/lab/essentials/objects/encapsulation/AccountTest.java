package lab.essentials.objects.encapsulation;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {
    @Test
    void accountEncapsulatesItsBalance() {
        Account account = new Account("Alex");
        account.deposit(new BigDecimal("12.50"));

        assertEquals("Alex", account.getOwner());
        assertEquals(new BigDecimal("12.50"), account.getBalance());
        assertThrows(IllegalArgumentException.class, () -> account.deposit(new BigDecimal("-1")));
        assertEquals(new BigDecimal("12.50"), account.getBalance());
    }

    @Test
    void accountRejectsInvalidInitialStateAndNullAmounts() {
        assertThrows(NullPointerException.class, () -> new Account(null));
        assertThrows(NullPointerException.class, () -> new Account("Alex", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Account("Alex", new BigDecimal("-0.01")));
        assertThrows(NullPointerException.class, () -> new Account("Alex").deposit(null));
        assertEquals("USD", Account.getCurrency());
    }
}
