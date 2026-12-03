package lab.essentials.inheritance.payroll;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PayrollTest {
    @Test
    void dispatchesPaymentsAndDescriptionsUsingRuntimeType() {
        Employee regular = new RegularEmployee("Alex", 10, new BigDecimal("20.00"));
        Employee outsourced = new OutsourcedEmployee("Sam", 8, new BigDecimal("25.00"),
                new BigDecimal("30.00"));

        assertEquals(new BigDecimal("200.00"), regular.payment());
        assertEquals(new BigDecimal("230.00"), outsourced.payment());
        assertEquals(new BigDecimal("430.00"), PayrollExample.total(List.of(regular, outsourced)));
        assertEquals("Employee: Sam (outsourced)", outsourced.description());
        assertEquals("Additional charge: 30.00", PayrollExample.explainDowncast(outsourced));
        assertEquals("No outsourced charge", PayrollExample.explainDowncast(regular));
    }

    @Test
    void castsAreCheckedAtRuntime() {
        Employee outsourced = new OutsourcedEmployee("Sam", 8, BigDecimal.TEN, BigDecimal.ONE);
        Employee regular = new RegularEmployee("Alex", 1, BigDecimal.ONE);
        OutsourcedEmployee downcast = (OutsourcedEmployee) outsourced;

        assertEquals(BigDecimal.ONE, downcast.additionalCharge());
        assertThrows(ClassCastException.class, () -> {
            OutsourcedEmployee invalid = (OutsourcedEmployee) regular;
        });
        assertEquals("No outsourced charge", PayrollExample.explainDowncast(null));
    }

    @Test
    void constructorsRejectInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new RegularEmployee("", 1, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> new RegularEmployee("Alex", -1, BigDecimal.ONE));
        assertThrows(NullPointerException.class, () -> new RegularEmployee("Alex", 1, null));
        assertThrows(IllegalArgumentException.class,
                () -> new OutsourcedEmployee("Sam", 1, BigDecimal.ONE, BigDecimal.ONE.negate()));
    }
}
