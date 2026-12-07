package lab.essentials.interfaces.devices;

public class DeviceExample {
    public static void main(String[] args) {
        Printer printer = new Printer("Office printer");
        Device device = printer;
        Switchable switchable = printer;
        switchable.switchOn();
        System.out.println(device.name() + ": " + device.purpose() + ", on: " + switchable.isOn());
    }
}
