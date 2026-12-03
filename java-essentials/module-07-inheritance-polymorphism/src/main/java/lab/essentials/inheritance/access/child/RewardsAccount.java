package lab.essentials.inheritance.access.child;

import lab.essentials.inheritance.access.base.Account;

public class RewardsAccount extends Account {
    public RewardsAccount(String owner) {
        super(owner);
    }

    public void reward() {
        addPoint();
    }

    public int points() {
        return points;
    }

    public int pointsOf(RewardsAccount other) {
        return other.points;
    }
}
