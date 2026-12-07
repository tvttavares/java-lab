package lab.essentials.interfaces.devices;

public class Printer extends Device implements Switchable {
    public Printer(String name) {
        super(name);
    }

    @Override
    public void switchOn() {
        turnOn();
    }

    @Override
    public String purpose() {
        return "Print documents";
    }
}
