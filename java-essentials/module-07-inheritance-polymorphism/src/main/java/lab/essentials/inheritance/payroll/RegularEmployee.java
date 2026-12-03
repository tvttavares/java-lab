package lab.essentials.inheritance.payroll;

import java.math.BigDecimal;

public final class RegularEmployee extends Employee {
    public RegularEmployee(String name, int hours, BigDecimal hourlyRate) {
        super(name, hours, hourlyRate);
    }

    @Override
    public BigDecimal payment() {
        return hourlyPay();
    }

    @Override
    public String description() {
        return super.description() + " (regular)";
    }
}
