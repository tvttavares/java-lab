package lab.essentials.objects.geometry;

public class TriangleExamples {
    public static void main(String[] args) {
        double base = 4;
        double height = 3;
        double proceduralArea = base * height / 2;

        Triangle triangle = new Triangle(base, height);
        TriangleRecord record = new TriangleRecord(base, height);
        System.out.println("Procedural area: " + proceduralArea);
        System.out.println(triangle + ", area: " + triangle.area());
        System.out.println(record + ", area: " + record.area());
    }
}
