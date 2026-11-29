package lab.essentials.objects.encapsulation;

import java.math.BigDecimal;
import java.util.Objects;

public class Account {
    private static final String CURRENCY = "USD";
    private final String owner;
    private BigDecimal balance;

    public Account(String owner) {
        this(owner, BigDecimal.ZERO);
    }

    public Account(String owner, BigDecimal initialBalance) {
        this.owner = Objects.requireNonNull(owner, "owner");
        requireNonNegative(initialBalance);
        this.balance = initialBalance;
    }

    public String getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public static String getCurrency() {
        return CURRENCY;
    }

    public void deposit(BigDecimal amount) {
        requireNonNegative(amount);
        balance = balance.add(amount);
    }

    private static void requireNonNegative(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("Amount must not be negative");
        }
    }

    @Override
    public String toString() {
        return "Account[owner=" + owner + ", balance=" + balance + " " + CURRENCY + "]";
    }
}
