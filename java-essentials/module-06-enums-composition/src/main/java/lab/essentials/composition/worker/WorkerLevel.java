package lab.essentials.composition.worker;

public enum WorkerLevel {
    JUNIOR("Junior"),
    MID_LEVEL("Mid-level"),
    SENIOR("Senior");

    private final String label;

    WorkerLevel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
