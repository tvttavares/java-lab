package lab.essentials.interfaces.devices;

import java.util.Objects;

public abstract class Device {
    private final String name;
    private boolean on;

    protected Device(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public String name() {
        return name;
    }

    protected void turnOn() {
        on = true;
    }

    public boolean isOn() {
        return on;
    }

    public abstract String purpose();
}
