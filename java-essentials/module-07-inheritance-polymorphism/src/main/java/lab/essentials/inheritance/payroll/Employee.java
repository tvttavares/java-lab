package lab.essentials.inheritance.payroll;

import java.math.BigDecimal;
import java.util.Objects;

public abstract class Employee {
    private final String name;
    private final int hours;
    private final BigDecimal hourlyRate;

    protected Employee(String name, int hours, BigDecimal hourlyRate) {
        this.name = Objects.requireNonNull(name, "name");
        this.hourlyRate = Objects.requireNonNull(hourlyRate, "hourlyRate");
        if (name.isBlank() || hours < 0 || hourlyRate.signum() < 0) {
            throw new IllegalArgumentException("Name must not be blank; hours and rate must be non-negative");
        }
        this.hours = hours;
    }

    public final String name() {
        return name;
    }

    protected final BigDecimal hourlyPay() {
        return hourlyRate.multiply(BigDecimal.valueOf(hours));
    }

    public abstract BigDecimal payment();

    public String description() {
        return "Employee: " + name;
    }
}
