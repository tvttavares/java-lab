package lab.essentials.syntax;

public class BitwiseOperators {
    private static final int READ = 0b0001;
    private static final int WRITE = 0b0010;
    private static final int EXECUTE = 0b0100;

    public static boolean hasPermission(int permissions, int permission) {
        // AND keeps only bits set in both operands; a non-zero result means the bit is present.
        return (permissions & permission) != 0;
    }

    public static int grantPermission(int permissions, int permission) {
        // OR sets each bit that is set in either operand.
        return permissions | permission;
    }

    public static int togglePermission(int permissions, int permission) {
        // XOR sets a bit when the operands differ, so it toggles the selected bit.
        return permissions ^ permission;
    }

    public static int removePermission(int permissions, int permission) {
        // Complement flips every bit; AND with it clears the selected permission bit.
        return permissions & ~permission;
    }

    public static void main(String[] args) {
        int permissions = READ | WRITE;
        System.out.printf("READ=%4s, WRITE=%4s, EXECUTE=%4s%n",
                Integer.toBinaryString(READ),
                Integer.toBinaryString(WRITE),
                Integer.toBinaryString(EXECUTE));
        System.out.println("has READ: " + hasPermission(permissions, READ));
        System.out.println("grant EXECUTE: " + grantPermission(permissions, EXECUTE));
        System.out.println("toggle WRITE: " + togglePermission(permissions, WRITE));
        System.out.println("remove WRITE: " + removePermission(permissions, WRITE));

        // int bitwise operations use 32-bit signed two's-complement values.
        System.out.println("~5: " + ~5);
        System.out.println("5 << 1: " + (5 << 1));
        System.out.println("-8 >> 1 (sign bit preserved): " + (-8 >> 1));
        System.out.println("-8 >>> 1 (zero bits shifted in): " + (-8 >>> 1));
    }
}
