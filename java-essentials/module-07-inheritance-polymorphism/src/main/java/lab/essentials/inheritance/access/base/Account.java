package lab.essentials.inheritance.access.base;

public class Account {
    private final String owner;
    protected int points;
    int packageCode = 42;

    public Account(String owner) {
        this.owner = java.util.Objects.requireNonNull(owner, "owner");
    }

    public String owner() {
        return owner;
    }

    protected void addPoint() {
        points++;
    }
}
