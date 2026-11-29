package lab.essentials.objects.geometry;

public record TriangleRecord(double base, double height) {
    public TriangleRecord {
        if (base <= 0 || height <= 0) {
            throw new IllegalArgumentException("Base and height must be positive");
        }
    }

    public double area() {
        return base * height / 2;
    }
}
