package lab.essentials.inheritance.payroll;

import java.math.BigDecimal;
import java.util.Objects;

public final class OutsourcedEmployee extends Employee {
    private final BigDecimal additionalCharge;

    public OutsourcedEmployee(String name, int hours, BigDecimal hourlyRate, BigDecimal additionalCharge) {
        super(name, hours, hourlyRate);
        this.additionalCharge = Objects.requireNonNull(additionalCharge, "additionalCharge");
        if (additionalCharge.signum() < 0) {
            throw new IllegalArgumentException("Additional charge must be non-negative");
        }
    }

    @Override
    public BigDecimal payment() {
        return hourlyPay().add(additionalCharge);
    }

    @Override
    public String description() {
        return super.description() + " (outsourced)";
    }

    public BigDecimal additionalCharge() {
        return additionalCharge;
    }
}
