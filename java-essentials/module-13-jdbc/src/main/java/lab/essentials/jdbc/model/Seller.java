package lab.essentials.jdbc.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/** A seller belongs to one department. BigDecimal maps to SQL DECIMAL without floating-point rounding. */
public record Seller(Integer id, String name, String email, LocalDate birthDate,
                     BigDecimal baseSalary, Department department) {
    public Seller {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(birthDate, "birthDate");
        Objects.requireNonNull(baseSalary, "baseSalary");
        Objects.requireNonNull(department, "department");
        if ((id != null && id <= 0) || name.isBlank() || email.isBlank() || baseSalary.signum() < 0) {
            throw new IllegalArgumentException("Seller requires a positive ID (or null), name, email, and nonnegative salary");
        }
    }
}
