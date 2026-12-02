package lab.essentials.composition.worker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public class WorkerExample {
    public static void main(String[] args) {
        Department engineering = new Department("Engineering");
        Worker worker = new Worker("Alex", WorkerLevel.MID_LEVEL,
                new BigDecimal("1000.00"), engineering);
        worker.addContract(LocalDate.of(2025, 3, 10), new BigDecimal("50.00"), 10);
        worker.addContract(LocalDate.of(2025, 3, 25), new BigDecimal("30.00"), 5);
        worker.addContract(LocalDate.of(2025, 4, 1), new BigDecimal("40.00"), 3);

        YearMonth month = YearMonth.of(2025, 3);
        System.out.println("Worker: " + worker.name());
        System.out.println("Level: " + worker.level().label());
        System.out.println("Department: " + worker.department().name());
        System.out.println("Contracts: " + worker.contracts().size());
        System.out.println("Income for " + month + ": " + worker.income(month));
    }
}
