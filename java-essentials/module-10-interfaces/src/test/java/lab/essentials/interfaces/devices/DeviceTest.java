package lab.essentials.interfaces.devices;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeviceTest {
    @Test
    void classInheritanceAndInterfaceContractShareTheSameInstance() {
        Printer printer = new Printer("Office");
        Device device = printer;
        Switchable switchable = printer;
        assertFalse(switchable.isOn());
        switchable.switchOn();
        assertTrue(device.isOn());
        assertEquals("Office", device.name());
        assertEquals("Print documents", device.purpose());
    }
}
