package lab.essentials.syntax;

public class VariablesAndMath {
    public static void main(String[] args) {
        int count = 7;
        double average = (double) count / 2;
        int truncated = (int) 3.9;
        boolean enabled = true;
        char initial = 'J';
        int flags = 0b0101 | 0b0010;

        System.out.printf("average=%.1f, truncated=%d, enabled=%b, initial=%c%n",
                average, truncated, enabled, initial);
        System.out.printf("flags=%d, square root=%.1f%n", flags, Math.sqrt(81));
    }
}
