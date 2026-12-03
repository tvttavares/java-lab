package lab.essentials.inheritance.shapes;

public abstract class Shape {
    public abstract double area();

    public final boolean hasLargerAreaThan(Shape other) {
        return area() > other.area();
    }
}
