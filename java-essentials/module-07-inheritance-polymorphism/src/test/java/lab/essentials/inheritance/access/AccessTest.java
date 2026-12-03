package lab.essentials.inheritance.access;

import lab.essentials.inheritance.access.base.Account;
import lab.essentials.inheritance.access.base.PackagePeer;
import lab.essentials.inheritance.access.child.RewardsAccount;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccessTest {
    @Test
    void subclassAndSamePackagePeerUseTheirPermittedAccess() {
        RewardsAccount account = new RewardsAccount("Ada");
        Account asBase = account;
        account.reward();

        assertEquals("Ada", asBase.owner());
        assertEquals(1, account.points());
        assertEquals(1, account.pointsOf(account));
        assertEquals(1, PackagePeer.readProtectedPoints(asBase));
        assertEquals(42, PackagePeer.readPackageCode(asBase));
    }
}
