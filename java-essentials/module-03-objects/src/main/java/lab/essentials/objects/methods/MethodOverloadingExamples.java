package lab.essentials.objects.methods;

public class MethodOverloadingExamples {
    public static double area(double side) {
        return side * side;
    }

    public static double area(double width, double height) {
        return width * height;
    }

    public static String describe(String label) {
        return "Item: " + label;
    }

    public static String describe(String label, int quantity) {
        return "Item: " + label + ", quantity: " + quantity;
    }

    public static void main(String[] args) {
        System.out.println("square area: " + area(4));
        System.out.println("rectangle area: " + area(4, 3));
        System.out.println(describe("notebook"));
        System.out.println(describe("notebook", 2));
    }
}
