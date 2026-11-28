package lab.essentials.syntax;

public class ControlFlow {
    public static String describeScore(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be between 0 and 100");
        }
        return switch (score / 10) {
            case 10, 9 -> "excellent";
            case 8, 7 -> "good";
            default -> score >= 60 ? "passing" : "needs practice";
        };
    }

    public static void main(String[] args) {
        System.out.println(describeScore(85));
        System.out.println(describeScore(55));
    }
}
