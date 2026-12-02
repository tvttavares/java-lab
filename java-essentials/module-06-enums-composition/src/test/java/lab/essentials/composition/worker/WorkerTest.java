package lab.essentials.composition.worker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkerTest {
    private final Department department = new Department("Engineering");
    private final Worker worker = new Worker("Alex", WorkerLevel.MID_LEVEL,
            new BigDecimal("1000.00"), department);

    @Test
    void sumsOnlyContractsInTheRequestedMonthAndYear() {
        worker.addContract(LocalDate.of(2025, 3, 10), new BigDecimal("50.00"), 10);
        worker.addContract(LocalDate.of(2025, 3, 25), new BigDecimal("30.00"), 5);
        worker.addContract(LocalDate.of(2025, 4, 1), new BigDecimal("40.00"), 3);
        worker.addContract(LocalDate.of(2024, 3, 10), new BigDecimal("999.00"), 1);

        assertEquals(new BigDecimal("1650.00"), worker.income(YearMonth.of(2025, 3)));
        assertEquals(new BigDecimal("1120.00"), worker.income(YearMonth.of(2025, 4)));
        assertEquals(new BigDecimal("1000.00"), worker.income(YearMonth.of(2025, 5)));
        assertSame(department, worker.department());
        assertEquals("Mid-level", worker.level().label());
    }

    @Test
    void removesOwnedContractAndReturnsAnUnmodifiableSnapshot() {
        Worker.HourContract contract =
                worker.addContract(LocalDate.of(2025, 3, 10), new BigDecimal("50.00"), 10);
        List<Worker.HourContract> snapshot = worker.contracts();

        assertEquals(new BigDecimal("500.00"), contract.totalValue());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        assertTrue(worker.removeContract(contract));
        assertFalse(worker.removeContract(contract));
        assertEquals(1, snapshot.size());
        assertTrue(worker.contracts().isEmpty());
        assertEquals(new BigDecimal("1000.00"), worker.income(YearMonth.of(2025, 3)));
    }

    @Test
    void rejectsInvalidInputsWithoutAddingAContract() {
        assertThrows(IllegalArgumentException.class, () -> new Department(" "));
        assertThrows(NullPointerException.class,
                () -> new Worker("Alex", null, BigDecimal.ZERO, department));
        assertThrows(IllegalArgumentException.class,
                () -> new Worker("Alex", WorkerLevel.JUNIOR, new BigDecimal("-0.01"), department));
        assertThrows(NullPointerException.class, () -> worker.addContract(null, BigDecimal.ONE, 1));
        assertThrows(NullPointerException.class,
                () -> worker.addContract(LocalDate.of(2025, 3, 1), null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> worker.addContract(LocalDate.of(2025, 3, 1), new BigDecimal("-1"), 1));
        assertThrows(IllegalArgumentException.class,
                () -> worker.addContract(LocalDate.of(2025, 3, 1), BigDecimal.ONE, 0));
        assertThrows(NullPointerException.class, () -> worker.income(null));
        assertTrue(worker.contracts().isEmpty());
    }

    @Test
    void enumLookupRequiresExactConstantName() {
        assertSame(WorkerLevel.SENIOR, WorkerLevel.valueOf("SENIOR"));
        assertThrows(IllegalArgumentException.class, () -> WorkerLevel.valueOf("senior"));
    }
}
