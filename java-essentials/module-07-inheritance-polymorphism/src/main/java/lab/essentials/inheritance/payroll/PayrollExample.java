package lab.essentials.inheritance.payroll;

import java.math.BigDecimal;
import java.util.List;

public class PayrollExample {
    public static BigDecimal total(List<Employee> employees) {
        BigDecimal total = BigDecimal.ZERO;
        for (Employee employee : employees) {
            total = total.add(employee.payment());
        }
        return total;
    }

    public static String explainDowncast(Employee employee) {
        if (employee instanceof OutsourcedEmployee outsourced) {
            return "Additional charge: " + outsourced.additionalCharge();
        }
        return "No outsourced charge";
    }

    public static void main(String[] args) {
        Employee regular = new RegularEmployee("Alex", 10, new BigDecimal("20.00"));
        Employee outsourced = new OutsourcedEmployee("Sam", 8, new BigDecimal("25.00"),
                new BigDecimal("30.00"));
        List<Employee> employees = List.of(regular, outsourced);
        for (Employee employee : employees) {
            System.out.println(employee.description() + " -> " + employee.payment());
            System.out.println(explainDowncast(employee));
        }
        System.out.println("Payroll total: " + total(employees));

        OutsourcedEmployee contractor = (OutsourcedEmployee) outsourced;
        System.out.println("Explicit downcast charge: " + contractor.additionalCharge());
    }
}
