package lab.essentials.inheritance.shapes;

import java.util.List;
import java.util.Locale;

public class ShapeExample {
    public static double totalArea(List<Shape> shapes) {
        double total = 0;
        for (Shape shape : shapes) {
            total += shape.area();
        }
        return total;
    }

    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(2), new Rectangle(3, 4));
        for (Shape shape : shapes) {
            System.out.printf(Locale.ROOT, "%s area: %.2f%n", shape.getClass().getSimpleName(), shape.area());
        }
        System.out.printf(Locale.ROOT, "Total area: %.2f%n", totalArea(shapes));
    }
}
