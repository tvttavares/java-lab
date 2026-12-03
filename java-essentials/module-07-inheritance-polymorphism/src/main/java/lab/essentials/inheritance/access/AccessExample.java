package lab.essentials.inheritance.access;

import lab.essentials.inheritance.access.base.Account;
import lab.essentials.inheritance.access.base.PackagePeer;
import lab.essentials.inheritance.access.child.RewardsAccount;

public class AccessExample {
    public static void main(String[] args) {
        RewardsAccount account = new RewardsAccount("Ada");
        account.reward();
        System.out.println(account.owner() + " has " + account.points() + " point");
        System.out.println("Same-package peer reads code: " + PackagePeer.readPackageCode(account));
        Account baseReference = account;
        System.out.println("Public method through base reference: " + baseReference.owner());
    }
}
