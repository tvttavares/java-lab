package lab.essentials.objects.geometry;

public class Triangle {
    private final double base;
    private final double height;

    public Triangle(double base, double height) {
        if (base <= 0 || height <= 0) {
            throw new IllegalArgumentException("Base and height must be positive");
        }
        this.base = base;
        this.height = height;
    }

    public double area() {
        return base * height / 2;
    }

    @Override
    public String toString() {
        return "Triangle[base=" + base + ", height=" + height + "]";
    }
}
