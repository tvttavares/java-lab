package lab.essentials.inheritance.access.base;

public class PackagePeer {
    public static int readPackageCode(Account account) {
        return account.packageCode;
    }

    public static int readProtectedPoints(Account account) {
        return account.points;
    }
}
