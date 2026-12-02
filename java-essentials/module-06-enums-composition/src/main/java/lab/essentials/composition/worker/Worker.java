package lab.essentials.composition.worker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Worker {
    private final String name;
    private final WorkerLevel level;
    private final BigDecimal baseSalary;
    private final Department department;
    private final List<HourContract> contracts = new ArrayList<>();

    public Worker(String name, WorkerLevel level, BigDecimal baseSalary, Department department) {
        this.name = Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Worker name must not be blank");
        }
        this.level = Objects.requireNonNull(level, "level");
        this.baseSalary = requireNonNegative(baseSalary, "baseSalary");
        this.department = Objects.requireNonNull(department, "department");
    }

    public String name() {
        return name;
    }

    public WorkerLevel level() {
        return level;
    }

    public Department department() {
        return department;
    }

    public HourContract addContract(LocalDate date, BigDecimal hourlyRate, int hours) {
        HourContract contract = new HourContract(date, hourlyRate, hours);
        contracts.add(contract);
        return contract;
    }

    public boolean removeContract(HourContract contract) {
        return contracts.remove(Objects.requireNonNull(contract, "contract"));
    }

    public List<HourContract> contracts() {
        return List.copyOf(contracts);
    }

    public BigDecimal income(YearMonth month) {
        Objects.requireNonNull(month, "month");
        BigDecimal total = baseSalary;
        for (HourContract contract : contracts) {
            if (YearMonth.from(contract.date()).equals(month)) {
                total = total.add(contract.totalValue());
            }
        }
        return total;
    }

    private static BigDecimal requireNonNegative(BigDecimal amount, String name) {
        Objects.requireNonNull(amount, name);
        if (amount.signum() < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
        return amount;
    }

    public static final class HourContract {
        private final LocalDate date;
        private final BigDecimal hourlyRate;
        private final int hours;

        private HourContract(LocalDate date, BigDecimal hourlyRate, int hours) {
            this.date = Objects.requireNonNull(date, "date");
            this.hourlyRate = requireNonNegative(hourlyRate, "hourlyRate");
            if (hours <= 0) {
                throw new IllegalArgumentException("Hours must be positive");
            }
            this.hours = hours;
        }

        public LocalDate date() {
            return date;
        }

        public BigDecimal hourlyRate() {
            return hourlyRate;
        }

        public int hours() {
            return hours;
        }

        public BigDecimal totalValue() {
            return hourlyRate.multiply(BigDecimal.valueOf(hours));
        }
    }
}
