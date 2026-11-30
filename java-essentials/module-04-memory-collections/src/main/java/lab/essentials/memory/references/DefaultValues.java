package lab.essentials.memory.references;

import java.util.Arrays;

public class DefaultValues {
    private int count;
    private boolean enabled;
    private char initial;
    private String label;
    private int[] numbers;

    public int getCount() {
        return count;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public char getInitial() {
        return initial;
    }

    public String getLabel() {
        return label;
    }

    public int[] getNumbers() {
        return numbers;
    }

    public static void main(String[] args) {
        DefaultValues values = new DefaultValues();
        int[] array = new int[3];
        String[] names = new String[2];

        System.out.println("int field: " + values.getCount());
        System.out.println("boolean field: " + values.isEnabled());
        System.out.println("char field code point: " + (int) values.getInitial());
        System.out.println("reference fields: label=" + values.getLabel() + ", numbers=" + values.getNumbers());
        System.out.println("int array: " + Arrays.toString(array));
        System.out.println("reference array: " + Arrays.toString(names));
    }
}
