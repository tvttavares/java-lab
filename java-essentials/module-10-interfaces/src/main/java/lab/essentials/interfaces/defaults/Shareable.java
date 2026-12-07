package lab.essentials.interfaces.defaults;

public interface Shareable {
    default String describe() {
        return "Shareable item";
    }
}
